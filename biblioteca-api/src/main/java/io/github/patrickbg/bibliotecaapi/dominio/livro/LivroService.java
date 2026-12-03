package io.github.patrickbg.bibliotecaapi.dominio.livro;

import io.github.patrickbg.bibliotecaapi.common.exceptions.RegistroNaoEncontradoException;
import io.github.patrickbg.bibliotecaapi.common.exceptions.ValidationException;
import io.github.patrickbg.bibliotecaapi.dominio.autor.AutorRepository;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.GeneroAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.PaisOrigemAutor;
import io.github.patrickbg.bibliotecaapi.dominio.livro.dto.LivroDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.livro.dto.LivroForm;
import io.github.patrickbg.bibliotecaapi.dominio.livro.mapper.LivroMapper;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.GeneroLivro;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.IdiomaLivro;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;
import io.github.patrickbg.bibliotecaapi.dominio.saga.SagaRepository;
import io.github.patrickbg.bibliotecaapi.dominio.saga.SagaService;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.time.YearMonth;
import java.util.UUID;

import static io.github.patrickbg.bibliotecaapi.dominio.livro.LivroSpecs.*;

@Service
public class LivroService {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private LivroMapper livroMapper;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private LivroValidator livroValidator;

    @Autowired
    private SagaRepository sagaRepository;

    public LivroDetalhes criar (LivroForm livroForm){
        SagaEntity saga = buscarSagaOpcional(livroForm.sagaId());
        UUID autorIdEfetivo = (livroForm.autorId() != null)
                ? livroForm.autorId()
                : (saga != null && saga.getAutor() != null ? saga.getAutor().getId() : null);


        AutorEntity autor = null;
        if(livroForm.autorId() != null){
            autor = autorRepository.findById(livroForm.autorId()).orElseThrow(RegistroNaoEncontradoException::new);
        }

        var result = livroValidator.validar(livroForm, null);

        if(result.isInvalido()){
            throw new ValidationException(result.getCamposInvalidos());
        }

        LivroEntity entity = livroMapper.toEntity(livroForm,autor, saga);
        livroMapper.ajustarPaginasLidas(entity);
        livroRepository.save(entity);

        return livroMapper.toDetalhes(entity);
    }

    public LivroDetalhes obterDetalhes(UUID id){
        return livroRepository.findById(id)
                .map(livroMapper::toDetalhes)
                .orElseThrow(RegistroNaoEncontradoException::new);
    }

    public void atualizar(UUID id, @Valid LivroForm livroAtualizado){
        AutorEntity autor = null;
        if(livroAtualizado.autorId() != null){
            autor = autorRepository.findById(livroAtualizado.autorId())
                    .orElseThrow(() -> new RegistroNaoEncontradoException("Autor não encontrado"));
        }

        SagaEntity saga = null;
        if(livroAtualizado.sagaId() != null){
            saga = sagaRepository.findById(livroAtualizado.sagaId())
                    .orElseThrow(() -> new RegistroNaoEncontradoException("Saga não encontrada"));
        }

        //saga = buscarSagaOpcional(livroAtualizado.sagaId());


        var entity = livroRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Livro não encontrado"));
        var result = livroValidator.validar(livroAtualizado, id);

        if(result.isInvalido()){
            throw new ValidationException(result.getCamposInvalidos());
        }

        livroMapper.update(entity, livroAtualizado);
        entity.setAutor(autor);
        entity.setSaga(saga);

        if(saga == null){
            entity.setVolumeSaga(null);
        }

        livroMapper.ajustarPaginasLidas(entity);
        livroRepository.save(entity);
    }

    public Page<LivroDetalhes> listar (PageRequest pageRequest){
        return livroRepository.findAll(pageRequest).map(livroMapper::toDetalhes);
    }

    public void deletar(UUID id){
        var livro =  livroRepository.findById(id).orElseThrow(RegistroNaoEncontradoException::new);
        livroRepository.delete(livro);
    }

    public Page<LivroDetalhes> listar(
            PageRequest pageRequest,
            Year ano,
            StatusLivro status,
            UUID autorId,
            UUID sagaId,
            GeneroLivro genero,
            IdiomaLivro idioma,
            String titulo,
            GeneroAutor generoAutor,
            PaisOrigemAutor paisOrigem,
            String editora,
            YearMonth lidoEm){
        Specification<LivroEntity> spec = Specification.unrestricted();

        if(status != null){
            spec = spec.and(statusEqual(status));
        }

        if(autorId != null){
            spec = spec.and(autorEqual(autorId));
        }

        if(sagaId != null){
            spec = spec.and(sagaEqual(sagaId));
        }

        if(ano != null){
            spec = spec.and(anoEqual(ano));
        }

        if(genero != null){
            spec = spec.and(generoEqual(genero));
        }

        if(idioma != null){
            spec = spec.and(idiomaEqual(idioma));
        }

        if(titulo != null){
            spec = spec.and(tituloLike(titulo));
        }

        if(generoAutor != null){
            spec = spec.and(generoAutorEqual(generoAutor));
        }

        if(paisOrigem != null){
            spec = spec.and(paisOrigemEqual(paisOrigem));
        }

        if(editora != null){
            spec = spec.and(editoraLike(editora));
        }

        if(lidoEm != null){
            spec = spec.and(mesEqual(lidoEm));
        }

        var result = livroRepository.findAll(spec,pageRequest);

        return result.map(livroMapper::toDetalhes);
    }

    private SagaEntity buscarSagaOpcional(UUID sagaId) {
        if (sagaId == null) {
            return null;
        }
        return sagaRepository.findById(sagaId)
                .orElseThrow(RegistroNaoEncontradoException::new);
    }

}
