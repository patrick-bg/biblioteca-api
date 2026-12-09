package io.github.patrickbg.bibliotecaapi.dominio.autor.mapper;

import io.github.patrickbg.bibliotecaapi.dominio.autor.dto.AutorDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.autor.dto.AutorForm;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.LivroResumoCard;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AutorMapper {
     AutorEntity toEntity(AutorForm form);

     AutorDetalhes toDetalhes(AutorEntity entity);

     LivroResumoCard toLivroResumo(LivroEntity entity);

     void update(@MappingTarget AutorEntity entity, AutorForm dadosAtualizados);
}
