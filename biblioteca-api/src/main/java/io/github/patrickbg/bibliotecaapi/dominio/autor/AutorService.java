package io.github.patrickbg.bibliotecaapi.dominio.autor;

import io.github.patrickbg.bibliotecaapi.common.exceptions.OperacaoNaoPermitidaException;
import io.github.patrickbg.bibliotecaapi.common.exceptions.RegistroNaoEncontradoException;
import io.github.patrickbg.bibliotecaapi.common.exceptions.ValidationException;
import io.github.patrickbg.bibliotecaapi.dominio.autor.dto.AutorDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.autor.dto.AutorForm;
import io.github.patrickbg.bibliotecaapi.dominio.autor.mapper.AutorMapper;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.GeneroAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.PaisOrigemAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.StatusAutor;
import io.github.patrickbg.bibliotecaapi.dominio.citacao.CitacaoRepository;
import io.github.patrickbg.bibliotecaapi.dominio.citacao.dto.CitacaoResumo;
import io.github.patrickbg.bibliotecaapi.dominio.livro.LivroRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static io.github.patrickbg.bibliotecaapi.dominio.autor.AutorSpecs.*;

@Service
public class AutorService {

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private AutorMapper autorMapper;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private AutorValidator validator;

    @Autowired
    private AutorMapper mapper;

    @Autowired
    private CitacaoRepository citacaoRepository;

    public AutorDetalhes criar(AutorForm form){
        var result = validator.validar(form, null);

        if(result.isInvalido()){
            throw new ValidationException(result.getCamposInvalidos());
        }
        AutorEntity entity = mapper.toEntity(form);
        autorRepository.save(entity);
        return mapper.toDetalhes(entity);
    }

    @Transactional(readOnly = true)
    public AutorDetalhes obterDetalhes(UUID id){
        AutorEntity autor = autorRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Autor não encontrado."));

        AutorDetalhes base = autorMapper.toDetalhes(autor);
        List<CitacaoResumo> citacoes = citacaoRepository.findByAutorId(id)
                .stream()
                .map(autorMapper::toCitacaoResumo)
                .toList();

        return new AutorDetalhes(
                base.id(),
                base.nome(),
                base.dataNascimento(),
                base.dataFalecimento(),
                base.statusAutor(),
                base.generoAutor(),
                base.paisOrigem(),
                base.foto(),
                base.livros(),
                citacoes
        );
    }

    public void atualizar(UUID id, @Valid AutorForm dadosAtualizados) {
        var entity = autorRepository.findById(id).orElseThrow(RegistroNaoEncontradoException::new);
        var result = validator.validar(dadosAtualizados,id);

        if(result.isInvalido()){
            throw new ValidationException(result.getCamposInvalidos());
        }

        mapper.update(entity, dadosAtualizados);
        autorRepository.save(entity);
    }

    public Page<AutorDetalhes> listarAutores (
            PageRequest pageRequest,
            GeneroAutor generoAutor,
            PaisOrigemAutor paisOrigemAutor,
            String nome,
            StatusAutor statusAutor){
        Specification<AutorEntity> spec = Specification.unrestricted();

        if(generoAutor != null){
            spec = spec.and(generoAutorEqual(generoAutor));
        }

        if(paisOrigemAutor != null){
            spec = spec.and(paisOrigemEqual(paisOrigemAutor));
        }

        if(nome != null){
            spec = spec.and(nomeLike(nome));
        }

        if(statusAutor != null){
            spec = spec.and(statusAutorEqual(statusAutor));
        }

        var result = autorRepository.findAll(spec,pageRequest);

        return result.map(autorMapper::toDetalhes);
    }

    public Page<AutorDetalhes> listar (
            PageRequest pageRequest){
        return autorRepository.findAll(pageRequest).map(mapper::toDetalhes);
    }

    public void deletar(UUID id){
        var autor = autorRepository.findById(id).orElseThrow(RegistroNaoEncontradoException::new);
        if(livroRepository.existsByAutorId(id)){
            throw new OperacaoNaoPermitidaException("Não é possível excluir um autor que possui livros cadastrados.");
        }
        autorRepository.delete(autor);
    }

    public List<AutorDetalhes> listaAutores() {
        return autorRepository
                .findAll(Sort.by("nome"))
                .stream()
                .map(mapper::toDetalhes)
                .toList();
    }
}
