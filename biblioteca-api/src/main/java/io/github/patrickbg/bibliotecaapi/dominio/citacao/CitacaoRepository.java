package io.github.patrickbg.bibliotecaapi.dominio.citacao;

import io.github.patrickbg.bibliotecaapi.dominio.citacao.model.CitacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CitacaoRepository extends JpaRepository<CitacaoEntity, UUID> {

    @Query("""
            SELECT c
            FROM CitacaoEntity c
            JOIN FETCH c.livro l
            WHERE l.autor.id = :autorId
            ORDER BY c.dataCriacao DESC
""")
    List<CitacaoEntity> findByAutorId(@Param("autorId") UUID autorId);
}
