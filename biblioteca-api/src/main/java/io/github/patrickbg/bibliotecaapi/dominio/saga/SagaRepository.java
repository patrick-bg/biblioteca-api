package io.github.patrickbg.bibliotecaapi.dominio.saga;

import io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.SagaDashboardResumo;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaListagemResumo;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SagaRepository extends JpaRepository<SagaEntity, UUID>,
        JpaSpecificationExecutor<SagaEntity> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, UUID id);

    @Query("""
        SELECT DISTINCT s from SagaEntity s
        LEFT JOIN FETCH s.autor
        LEFT JOIN FETCH s.livros l
        WHERE s.id = :id
        ORDER BY l.volumeSaga ASC
""")
    Optional<SagaEntity> buscarPorIdComDetalhes(@Param("id") UUID id);

    @Query("""
        select l
        from SagaEntity l
        where ( :id is null or l.id != :id)
        and l.nome = :nome
""")
    List<LivroEntity> findByNomeAndNotId(@Param("nome") String nome, @Param("id") UUID id);

    @Query("""
        SELECT DISTINCT s FROM SagaEntity s
        LEFT JOIN FETCH s.autor
        ORDER BY s.nome ASC
""")
    List<SagaEntity> listarTodasComAutor();

    // Progresso de leitura das sagas
    @Query("""
    SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.SagaDashboardResumo(
        s.id,
        s.nome,
        COALESCE(a.nome, 'Vários Autores'),
        s.totalLivrosPrevistos,
        COUNT(l),
        SUM(CASE WHEN l.status = :statusLido THEN 1L ELSE 0L END),
        COALESCE(SUM(l.paginasTotais), 0L),
        COALESCE(SUM(l.paginasLidas), 0L)
    )
    FROM SagaEntity s
    LEFT JOIN s.autor a
    LEFT JOIN s.livros l
    GROUP BY s.id, s.nome, a.nome, s.totalLivrosPrevistos
    ORDER BY COALESCE(SUM(l.paginasTotais), 0L) DESC
""")
    List<SagaDashboardResumo> buscarResumoSagas(@Param("statusLido") StatusLivro statusLido);

    default List<SagaDashboardResumo> buscarResumoSagas() {
        return buscarResumoSagas(StatusLivro.LIDO);

    }

    // Query para listagem de sagas
    @EntityGraph(attributePaths = {"autor", "livros"})
    @Query("""
        SELECT s FROM SagaEntity s
        LEFT JOIN s.autor a
        WHERE (:nome IS NULL OR LOWER(s.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
          AND (:autorId IS NULL OR a.id = :autorId)
    """)
    Page<SagaEntity> buscarPaginado(
            @Param("nome") String nome,
            @Param("autorId") UUID autorId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"autor", "livros"})
    @Query("SELECT s FROM SagaEntity s")
    List<SagaEntity> findAllComAutorELivros();
}
