package io.github.patrickbg.bibliotecaapi.dominio.saga;

import io.github.patrickbg.bibliotecaapi.common.exceptions.RegistroNaoEncontradoException;
import io.github.patrickbg.bibliotecaapi.common.exceptions.ValidationException;
import io.github.patrickbg.bibliotecaapi.dominio.autor.AutorRepository;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaForm;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaListagemResumo;
import io.github.patrickbg.bibliotecaapi.dominio.saga.mapper.SagaMapper;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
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

    @Transactional(readOnly = true)
    public Page<SagaListagemResumo> listarPaginado(String nome, UUID autorId, Pageable pageable) {
        String filtroNome = (nome != null && !nome.isBlank()) ? nome.trim() : "";
        return sagaRepository.buscarPaginado(filtroNome, autorId, pageable)
                .map(this::toListagemResumo);
    }

    private SagaListagemResumo toListagemResumo(SagaEntity saga) {
        List<LivroEntity> livros = saga.getLivros() != null ? saga.getLivros() : List.of();

        String urlCapa = livros.stream()
                .filter(l -> l.getUrlCapa() != null && !l.getUrlCapa().isBlank())
                .min(Comparator.comparing(LivroEntity::getVolumeSaga, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(LivroEntity::getUrlCapa)
                .orElse(null);

        long livrosCadastrados = livros.size();
        long livrosLidos = livros.stream().filter(l -> l.getStatus() == StatusLivro.LIDO).count();
        long livrosLendo = livros.stream().filter(l -> l.getStatus() == StatusLivro.LENDO).count();

        long totalPaginas = livros.stream()
                .mapToLong(l -> l.getPaginasTotais() != null ? l.getPaginasTotais() : 0L)
                .sum();

        Double notaMedia = livros.stream()
                .map(LivroEntity::getNota)
                .filter(Objects::nonNull)
                .mapToDouble(BigDecimal::doubleValue)
                .average()
                .stream()
                .map(m -> Math.round(m * 10.0) / 10.0)
                .boxed()
                .findFirst()
                .orElse(null);

        String statusLeitura = calcularStatus(saga.getTotalLivrosPrevistos(), livrosCadastrados, livrosLidos, livrosLendo);

        return new SagaListagemResumo(
                saga.getId(),
                saga.getNome(),
                urlCapa,
                saga.getTotalLivrosPrevistos(),
                livrosCadastrados,
                livrosLidos,
                totalPaginas,
                statusLeitura,
                notaMedia,
                saga.getAutor() != null ? saga.getAutor().getNome() : null,
                saga.getAutor() != null ? saga.getAutor().getId() : null
        );
    }

    private String calcularStatus(Integer previstos, long cadastrados, long lidos, long lendo) {
        long meta = (previstos != null && previstos > 0) ? previstos : cadastrados;
        if (lidos == 0 && lendo == 0) {
            return "NÃO INICIADA";
        }
        if (meta > 0 && lidos >= meta) {
            return "FINALIZADA";
        }
        return "LENDO";
    }
}
