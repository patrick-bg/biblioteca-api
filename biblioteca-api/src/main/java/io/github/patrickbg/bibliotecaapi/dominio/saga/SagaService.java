package io.github.patrickbg.bibliotecaapi.dominio.saga;

import io.github.patrickbg.bibliotecaapi.common.exceptions.RegistroNaoEncontradoException;
import io.github.patrickbg.bibliotecaapi.common.exceptions.ValidationException;
import io.github.patrickbg.bibliotecaapi.dominio.autor.AutorRepository;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaForm;
import io.github.patrickbg.bibliotecaapi.dominio.saga.mapper.SagaMapper;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static io.github.patrickbg.bibliotecaapi.dominio.saga.SagaSpecs.*;

@Service
@RequiredArgsConstructor
public class SagaService {

    @Autowired
    private SagaRepository sagaRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private SagaMapper sagaMapper;

    @Autowired
    private SagaValidator sagaValidator;

    @Transactional
    public SagaDetalhes salvar(SagaForm form){

        AutorEntity autor = null;
        if(form.autorId() != null){
            autor = autorRepository.findById(form.autorId()).orElseThrow(RegistroNaoEncontradoException::new);
        }

        var result = sagaValidator.validarSaga(form, null);

        if(result.isInvalido()){
            throw new ValidationException(result.getCamposInvalidos());
        }

        SagaEntity entity = sagaMapper.toEntity(form, autor);
        entity.setNome(form.nome().trim());

        sagaRepository.save(entity);
        return sagaMapper.toDetalhes(entity);
    }

    @Transactional(readOnly = true)
    public SagaDetalhes obterDetalhes(UUID id){
        return sagaRepository.buscarPorIdComDetalhes(id)
                .map(sagaMapper::toDetalhes)
                .orElseThrow(RegistroNaoEncontradoException::new);
    }

    @Transactional(readOnly = true)
    public List<SagaDetalhes> listarTodas() {
        return sagaRepository.listarTodasComAutor()
                .stream()
                .map(sagaMapper::toDetalhes)
                .toList();
    }

    @Transactional
    public void atualizar(UUID id, SagaForm sagaAtualizada){
        AutorEntity autor = null;
        if(sagaAtualizada.autorId() != null){
            autor = autorRepository.findById(sagaAtualizada.autorId())
                    .orElseThrow(RegistroNaoEncontradoException::new);
        }
        var entity = sagaRepository.findById(id)
                .orElseThrow(RegistroNaoEncontradoException::new);

        var result = sagaValidator.validarSaga(sagaAtualizada,id);

        if(result.isInvalido()){
            throw new ValidationException(result.getCamposInvalidos());
        }

        sagaMapper.update(entity, sagaAtualizada);
        entity.setNome(sagaAtualizada.nome().trim());
        entity.setAutor(autor);

        sagaRepository.save(entity);
    }

    @Transactional
    public void deletar(UUID id) {
        var saga = sagaRepository.buscarPorIdComDetalhes(id)
                .orElseThrow(RegistroNaoEncontradoException::new);

        if (saga.getLivros() != null) {
            saga.getLivros().forEach(livro -> {
                livro.setSaga(null);
                livro.setVolumeSaga(null);
            });
        }

        sagaRepository.delete(saga);
    }

    private AutorEntity buscarAutorOpcional(UUID autorId) {
        if (autorId == null) {
            return null;
        }
        return autorRepository.findById(autorId)
                .orElseThrow(RegistroNaoEncontradoException::new);
    }


    public Page<SagaDetalhes> listar(
            PageRequest pageRequest,
            String nome,
            Integer livrosPrevistos,
            UUID autorId
    ) {
        Specification<SagaEntity> spec = Specification.unrestricted();

        if(autorId != null){
            spec = spec.and(autorEqual(autorId));
        }

        if(nome != null){
            spec = spec.and(nomeLike(nome));
        }

        if(livrosPrevistos != null){
            spec = spec.and(livrosPrevistosEqual(livrosPrevistos));
        }

        var result = sagaRepository.findAll(spec, pageRequest);

        return result.map(sagaMapper::toDetalhes);
    }
}
