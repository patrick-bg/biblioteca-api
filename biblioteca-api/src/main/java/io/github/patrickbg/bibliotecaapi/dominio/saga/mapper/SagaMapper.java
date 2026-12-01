package io.github.patrickbg.bibliotecaapi.dominio.saga.mapper;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.LivroResumoSaga;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaForm;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SagaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "livros", ignore = true)
    @Mapping(target = "nome", source = "form.nome")
    @Mapping(target = "totalLivrosPrevistos", source = "form.livrosPrevistos")
    @Mapping(target = "autor", source = "autor")
    SagaEntity toEntity(SagaForm form, AutorEntity autor);

    @Mapping(target = "autorNome", source = "autor.nome")
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "livros", source = "livros")
    @Mapping(target = "livrosPrevistos", source = "totalLivrosPrevistos")
    SagaDetalhes toDetalhes(SagaEntity entity);

    LivroResumoSaga toLivroResumo(LivroEntity livro);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "livros", ignore = true)
    @Mapping(target = "totalLivrosPrevistos", source = "livrosPrevistos")
    void update(@MappingTarget SagaEntity entity, SagaForm sagaAtualizada);
}
