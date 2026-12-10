package io.github.patrickbg.bibliotecaapi.dominio.livro.mapper;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.citacao.dto.CitacaoResumo;
import io.github.patrickbg.bibliotecaapi.dominio.citacao.model.CitacaoEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.dto.LivroDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.livro.dto.LivroForm;
import io.github.patrickbg.bibliotecaapi.dominio.livro.dto.SessaoLeituraResumo;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.SessaoLeituraEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LivroMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autor", source = "autor")
    @Mapping(target = "saga", source = "saga")
    @Mapping(target = "sessoes", ignore = true)
    @Mapping(target = "citacoes", ignore = true)
    LivroEntity toEntity(LivroForm form, AutorEntity autor, SagaEntity saga);

    @Mapping(target = "autorNome", source = "autor.nome")
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "sagaId", source = "saga.id")
    @Mapping(target = "sagaNome", source = "saga.nome")
    LivroDetalhes toDetalhes(LivroEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "saga", ignore = true)
    @Mapping(target = "sessoes", ignore = true)
    @Mapping(target = "citacoes", ignore = true)
    void updateEntityFromForm(LivroForm form, @MappingTarget LivroEntity entity);

    SessaoLeituraResumo toSessaoResumo(SessaoLeituraEntity sessao);

    @Mapping(target = "livroId", source = "livro.id")
    @Mapping(target = "livroTitulo", source = "livro.titulo")
    CitacaoResumo toCitacaoResumo(CitacaoEntity citacao);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "saga", ignore = true)
    void update(@MappingTarget LivroEntity entity, LivroForm dadosAtualizados);

    @AfterMapping
    default void ajustarPaginasLidas(@MappingTarget LivroEntity entity){
        if(entity.getStatus() == StatusLivro.LIDO){
            entity.setPaginasLidas(entity.getPaginasTotais());
        }
        if (entity.getStatus() == StatusLivro.BACKLOG){
            entity.setPaginasLidas(0);
        }
    }
}
