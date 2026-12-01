package io.github.patrickbg.bibliotecaapi.dominio.livro;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.GeneroAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.PaisOrigemAutor;
import io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.*;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LivroRepository
        extends JpaRepository<LivroEntity, UUID>, JpaSpecificationExecutor<LivroEntity> {

    // Busca por título
    Optional<LivroEntity> findByTitulo(String titulo);

    // Verificação de repetição de autor cadastrado
    @Query("""
        select l
        from LivroEntity l
        where ( :id is null or l.id != :id)
        and l.titulo = :titulo
""")
    List<LivroEntity> findByTituloAndNotId(@Param("titulo") String titulo, @Param("id") UUID id);

    // Verificação de existência de autor
    boolean existsByAutorId(UUID id);

    // Total de livros por STATUS
    Integer countByStatus(StatusLivro statusLivro);

    // Total de livros LIDOS no ano informado
    Integer countByStatusAndLidoEmBetween(StatusLivro status, YearMonth inicio, YearMonth fim);

    // Lidos no ano agrupados por Gênero do Livro
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.LidosGeneroResumo(l.genero, COUNT(l))
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
            GROUP BY l.genero
            ORDER BY COUNT(l) DESC
            """)
    List<LidosGeneroResumo> buscarLidosPorGeneroNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);

    // Lidos no ano agrupados por Gênero do Autor
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.autor.generoAutor, COUNT(l))
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
            GROUP BY l.autor.generoAutor
            ORDER BY COUNT(l) DESC
            """)
    List<LidosGeneroResumo> buscarLidosPorGeneroAutorNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);

    // Lidos no ano agrupados por Formato (Físico ou E-book)
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.formato, COUNT(l))
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
            GROUP BY l.formato
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<FormatoLivro>> buscarLidosPorFormatoNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);

    // Lidos no ano agrupados por Idioma
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.idioma, COUNT(l))
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
            GROUP BY l.idioma
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<IdiomaLivro>> buscarLidosPorIdiomaNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);

    // Lidos no ano agrupados por País de Origem do Autor
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.autor.paisOrigem, COUNT(l))
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
            GROUP BY l.autor.paisOrigem
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<PaisOrigemAutor>> buscarLidosPorPaisAutorNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);


    // Ranking dos autores lidos no ano
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.AutorRankingResumo(l.autor.id, l.autor.nome, COUNT(l))
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
            GROUP BY l.autor.id, l.autor.nome
            ORDER BY COUNT(l) DESC
            """)
    List<AutorRankingResumo> buscarRankingAutoresNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim,
            Pageable pageable);

    //Livros lidos no ano
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.LivroResumoCard(
                l.id, l.titulo, l.urlCapa, l.nota, l.paginasLidas, l.paginasTotais, l.status
            )
            FROM LivroEntity l
            WHERE l.status = 'LIDO'
              AND l.lidoEm BETWEEN :inicio AND :fim
            ORDER BY l.lidoEm DESC, l.dataAtualizacao DESC
            """)
    List<LivroResumoCard> buscarLivrosLidosNoPeriodo(
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);

    // --- MÉTRICAS GERAIS DA ESTANTE INTEIRA ---

    // Ranking de autores na estante
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.AutorRankingResumo(
                l.autor.id, l.autor.nome, COUNT(l)
            )
            FROM LivroEntity l
            WHERE l.status IN ('LIDO', 'LENDO', 'BACKLOG')
            GROUP BY l.autor.id, l.autor.nome
            ORDER BY COUNT(l) DESC
            """)
    List<AutorRankingResumo> buscarRankingAutoresEstante(Pageable pageable);

    // Status de leituras na estante
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.status, COUNT(l))
            FROM LivroEntity l
            GROUP BY l.status
            """)
    List<ContagemResumo<StatusLivro>> contarPorStatusGeral();

    // Genero de livros na estante
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.genero, COUNT(l))
            FROM LivroEntity l
            GROUP BY l.genero
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<GeneroLivro>> contarEstantePorGenero();

    // Genero do autor na estante
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.autor.generoAutor, COUNT(l))
            FROM LivroEntity l
            GROUP BY l.autor.generoAutor
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<GeneroAutor>> contarEstantePorGeneroAutor();

    // Formato do livro na estante
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.formato, COUNT(l))
            FROM LivroEntity l
            GROUP BY l.formato
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<FormatoLivro>> contarEstantePorFormato();

    // Idioma do livro na estante
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.idioma, COUNT(l))
            FROM LivroEntity l
            GROUP BY l.idioma
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<IdiomaLivro>> contarEstantePorIdioma();

    // País de origem do autor na estante
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.ContagemResumo(l.autor.paisOrigem, COUNT(l))
            FROM LivroEntity l
            GROUP BY l.autor.paisOrigem
            ORDER BY COUNT(l) DESC
            """)
    List<ContagemResumo<PaisOrigemAutor>> contarEstantePorPaisAutor(Pageable pageable);

    // Estante por editora
    @Query("""
        SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.EditoraResumo(l.editora, COUNT(l))
        FROM LivroEntity l
        WHERE l.editora IS NOT NULL
        GROUP BY l.editora
        ORDER BY COUNT(l) DESC
        """)
    List<EditoraResumo> contarEstantePorEditora(Pageable pageable);

    // --- PÁGINAS LIDAS E MÉDIA DE NOTAS ---

    // Páginas lidas no ano
    @Query("""
            SELECT COALESCE(SUM(l.paginasTotais), 0L)
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
            """)
    Long somarPaginasLidasNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);

    // Total de páginas lidas
    @Query("""
            SELECT COALESCE(SUM(
                CASE 
                    WHEN l.status = 'LIDO' THEN l.paginasTotais 
                    WHEN l.status IN ('LENDO', 'RELEITURA') THEN COALESCE(l.paginasLidas, 0) 
                    ELSE 0 
                END
            ), 0L)
            FROM LivroEntity l
            """)
    Long somarPaginasLidasTotal();

    // Média da nota da leitura no ano
    @Query("""
            SELECT COALESCE(AVG(l.nota), 0.0)
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.lidoEm BETWEEN :inicio AND :fim
              AND l.nota IS NOT NULL
            """)
    Double calcularMediaNotaNoPeriodo(
            @Param("status") StatusLivro status,
            @Param("inicio") YearMonth inicio,
            @Param("fim") YearMonth fim);

    // Média da nota de leitura na estante
    @Query("""
            SELECT COALESCE(AVG(l.nota), 0.0)
            FROM LivroEntity l
            WHERE l.status = :status
              AND l.nota IS NOT NULL
            """)
    Double calcularMediaNotaTotal(@Param("status") StatusLivro status);

    // Leituras com nota 5
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.LivroResumoCard(
                l.id, l.titulo, l.urlCapa, l.nota, l.paginasLidas, l.paginasTotais, l.status
            )
            FROM LivroEntity l
            WHERE l.nota = 5.0
                        AND l.status = 'LIDO'
            ORDER BY l.lidoEm DESC, l.titulo ASC
            """)
    List<LivroResumoCard> buscarLivrosNotaCinco();

    // --- VALOR TOTAL INVESTIDO ---

    @Query("SELECT COALESCE(SUM(l.preco), 0) FROM LivroEntity l")
    BigDecimal somarValorTotalInvestido();

    // --- DADOS DE LIVROS ---

    // Leituras atuais
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.LivroResumoCard(
                l.id, l.titulo, l.urlCapa, l.nota, l.paginasLidas, l.paginasTotais, l.status
            )
            FROM LivroEntity l
            WHERE l.status IN ('LENDO', 'RELEITURA')
            ORDER BY l.dataAtualizacao DESC
            """)
    List<LivroResumoCard> buscarLeiturasAtuais();

    // Livros na tbr
    @Query("""
            SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.LivroResumoCard(
                l.id, l.titulo, l.urlCapa, l.nota, l.paginasLidas, l.paginasTotais, l.status
            )
            FROM LivroEntity l
            WHERE l.status = 'BACKLOG'
            ORDER BY l.dataAtualizacao DESC
            """)
    List<LivroResumoCard> buscarLivrosBacklog();

    // Anos com mais livros publicados
    @Query("""
        SELECT NEW io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.AnoResumo(YEAR(l.dataPublicacao), COUNT(l))
        FROM LivroEntity l
        WHERE l.dataPublicacao IS NOT NULL
        GROUP BY YEAR(l.dataPublicacao)
        ORDER BY COUNT(l) DESC, YEAR(l.dataPublicacao) DESC
        """)
    List<AnoResumo> contarTopAnosPublicacao(Pageable pageable);


    @Query(value = """
    SELECT CAST(SUBSTRING(l.lido_em, 1, 4) AS INTEGER) AS ano,
           COUNT(*) AS quantidade
    FROM livro l
    WHERE l.lido_em IS NOT NULL
      AND l.status = 'LIDO'
    GROUP BY SUBSTRING(l.lido_em, 1, 4)
    ORDER BY quantidade DESC, ano DESC
""", nativeQuery = true)
    List<AnoResumo> anosComLivrosMaisLidos(Pageable pageable);

    // Usado no cadastro (POST): verifica se já existe algum livro na saga com esse volume
    boolean existsBySagaIdAndVolumeSaga(UUID sagaId, Integer volumeSaga);

    // Usado na edição (PUT): verifica o mesmo, mas ignora o próprio livro que está sendo editado
    boolean existsBySagaIdAndVolumeSagaAndIdNot(UUID sagaId, Integer volumeSaga, UUID livroId);

}




