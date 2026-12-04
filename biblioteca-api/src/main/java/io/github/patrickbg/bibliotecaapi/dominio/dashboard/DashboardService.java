package io.github.patrickbg.bibliotecaapi.dominio.dashboard;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.*;
import io.github.patrickbg.bibliotecaapi.dominio.livro.LivroRepository;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;
import io.github.patrickbg.bibliotecaapi.dominio.saga.SagaRepository;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private SagaRepository sagaRepository;

    public Dashboard obterDashboardPorAno(Year ano){
        Year anoDashboardAtual = (ano != null) ? ano : Year.now();
        YearMonth inicioAno = anoDashboardAtual.atMonth(1);
        YearMonth fimAno = anoDashboardAtual.atMonth(12);

        // 1. Resumo de status (Backlog e Lendo = estante inteira; Lidos = filtrado por ano)
        Map<StatusLivro,Integer> contagemPorStatus = livroRepository.contarPorStatusGeral()
                .stream()
                .collect(Collectors.toMap(
                        ContagemResumo::categoria,
                        resumo -> (int) resumo.quantidade()
                ));

        int totalLivrosEstante = contagemPorStatus.values()
                .stream().mapToInt(Integer::intValue).sum();

        int backlog = contagemPorStatus.getOrDefault(StatusLivro.BACKLOG, 0);
        int lendo = contagemPorStatus.getOrDefault(StatusLivro.LENDO, 0)
                + contagemPorStatus.getOrDefault(StatusLivro.RELEITURA, 0);
        int lidosTotais = contagemPorStatus.getOrDefault(StatusLivro.LIDO,0);
        Integer lidosNoAno = livroRepository.countByStatusAndLidoEmBetween(StatusLivro.LIDO, inicioAno, fimAno);


        int lidos = (lidosNoAno != null) ? lidosNoAno : 0;

        long paginasNoAno = livroRepository.somarPaginasLidasNoPeriodo(StatusLivro.LIDO,  inicioAno, fimAno);
        long paginasTotal = livroRepository.somarPaginasLidasTotal();

        double mediaNotaNoAno = arredondarNota(
                livroRepository.calcularMediaNotaNoPeriodo(StatusLivro.LIDO, inicioAno, fimAno)
        );

        double mediaNotaTotal = arredondarNota(
                livroRepository.calcularMediaNotaTotal(StatusLivro.LIDO)
        );

        BigDecimal valorTotalInvestido = livroRepository.somarValorTotalInvestido();

        ResumoLeituras resumoLeituras = new ResumoLeituras(
                totalLivrosEstante,
                backlog,
                lendo,
                lidos,
                lidosTotais,
                paginasNoAno,
                paginasTotal,
                mediaNotaNoAno,
                mediaNotaTotal,
                valorTotalInvestido);

        var lidosPorGeneroNoAno = livroRepository.buscarLidosPorGeneroNoPeriodo(StatusLivro.LIDO, inicioAno, fimAno);
        var autoresMaisLidosNoAno = livroRepository.buscarRankingAutoresNoPeriodo(
                StatusLivro.LIDO,inicioAno,fimAno, PageRequest.of(0, 5)
        );
        var autoresNaEstante = livroRepository.buscarRankingAutoresEstante(PageRequest.of(0, 5));
        var estantePorGenero = livroRepository.contarEstantePorGenero();
        var estantePorGeneroAutor = livroRepository.contarEstantePorGeneroAutor();
        var estantePorFormato = livroRepository.contarEstantePorFormato();
        var estantePorEditora = livroRepository.contarEstantePorEditora(PageRequest.of(0, 5));
        var estantePorIdioma = livroRepository.contarEstantePorIdioma();
        var estantePorPaisAutor = livroRepository.contarEstantePorPaisAutor(PageRequest.of(0, 10));
        var leiturasAtuais = livroRepository.buscarLeiturasAtuais();
        var leiturasFinalizadasNoAno = livroRepository.buscarLivrosLidosNoPeriodo(inicioAno, fimAno);
        var livrosNotaCinco = livroRepository.buscarLivrosNotaCinco();
        var livrosBacklog = livroRepository.buscarLivrosBacklog();
        var anosComMaisLivrosPublicados = livroRepository.contarTopAnosPublicacao(PageRequest.of(0, 5));
        var anosComLivrosMaisLidos = livroRepository.anosComLivrosMaisLidos(PageRequest.of(0, 5));


        return new Dashboard(
                anoDashboardAtual,
                resumoLeituras,
                leiturasAtuais,
                leiturasFinalizadasNoAno,
                livrosNotaCinco,
                livrosBacklog,
                lidosPorGeneroNoAno,
                autoresMaisLidosNoAno,
                autoresNaEstante,
                estantePorGenero,
                estantePorGeneroAutor,
                estantePorFormato,
                estantePorEditora,
                estantePorIdioma,
                estantePorPaisAutor,
                anosComMaisLivrosPublicados,
                anosComLivrosMaisLidos
        );
    }

    private double arredondarNota(Double nota){
        if (nota == null || nota == 0.0){
            return 0.0;
        }
        return BigDecimal.valueOf(nota)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public DashboardSagasResponse obterResumoSagas(){
        List<SagaEntity> sagas = sagaRepository.findAllComAutorELivros();

        List<SagaProgresso> progressoList = sagas.stream()
                .map(this::toSagaProgresso)
                .sorted(Comparator.comparingDouble(SagaProgresso::percentualConcluido).reversed())
                .toList();

        long totalSagas = progressoList.size();
        long sagasFinalizadas = progressoList.stream()
                .filter(s -> s.percentualConcluido() >= 100.00)
                .count();

        long sagasEmAndamento = progressoList.stream()
                .filter(s -> s.percentualConcluido() > 0.0 && s.percentualConcluido() <100.0)
                .count();

        SagaProgresso sagaMaisPaginas = progressoList.stream()
                .filter(s -> s.totalPaginas() > 0)
                .max(Comparator.comparingLong(SagaProgresso::totalPaginas))
                .orElse(null);

        SagaProgresso sagaMelhorAvaliada = progressoList.stream()
                .filter(s -> s.notaMedia() != null)
                .max(Comparator.comparingDouble(SagaProgresso::notaMedia))
                .orElse(null);

        List<AutorSagaResumo> rankingAutores = calcularRankingAutores(sagas);

        return new DashboardSagasResponse(
                totalSagas,
                sagasFinalizadas,
                sagasEmAndamento,
                sagaMaisPaginas,
                sagaMelhorAvaliada,
                progressoList,
                rankingAutores
        );
    }

    private SagaProgresso toSagaProgresso(SagaEntity saga){
        List<LivroEntity> livros = saga.getLivros() != null ? saga.getLivros() : List.of();

        String urlCapa = livros.stream()
                .filter( l -> l.getUrlCapa() != null && !l.getUrlCapa().isBlank())
                .min(Comparator.comparing(LivroEntity::getVolumeSaga, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(LivroEntity::getUrlCapa)
                .orElse(null);

        long cadastrados = livros.size();
        long lidos = livros.stream().filter(l -> l.getStatus() == StatusLivro.LIDO).count();
        long totalPaginas = livros.stream().mapToLong(l -> l.getPaginasTotais() != null ? l.getPaginasTotais() : 0L).sum();
        long paginasLidas = livros.stream().mapToLong(l -> l.getPaginasLidas() != null ? l.getPaginasLidas() : 0L).sum();

        long meta = (saga.getTotalLivrosPrevistos() != null && saga.getTotalLivrosPrevistos() >0)
                ? saga.getTotalLivrosPrevistos()
                : cadastrados;

        double percentual = meta > 0 ? Math.min(100.0, Math.round(((double) lidos / meta) * 1000.0) / 10.0) : 0.0;

        OptionalDouble mediaOpt = livros.stream()
                .map(LivroEntity::getNota)
                .filter(Objects::nonNull)
                .mapToDouble(BigDecimal::doubleValue)
                .average();

        Double notaMedia = mediaOpt.isPresent()
                ? Math.round(mediaOpt.getAsDouble() * 10.0) / 10.0
                : null;

        return new SagaProgresso(
                saga.getId().toString(),
                saga.getNome(),
                saga.getAutor() != null ? saga.getAutor().getNome() : "Vários Autores",
                urlCapa,
                cadastrados,
                lidos,
                saga.getTotalLivrosPrevistos(),
                totalPaginas,
                paginasLidas,
                percentual,
                notaMedia
        );
    }

    private List<AutorSagaResumo> calcularRankingAutores(List<SagaEntity> sagas){
        return sagas.stream()
                .filter(s -> s.getAutor() != null)
                .collect(Collectors.groupingBy(SagaEntity::getAutor))
                .entrySet()
                .stream()
                .map(entry -> {
                    AutorEntity autor = entry.getKey();
                    List<SagaEntity> sagasDoAutor = entry.getValue();

                    long livrosLidos = sagasDoAutor.stream()
                            .flatMap(s -> s.getLivros().stream())
                            .filter(l -> l.getStatus() == StatusLivro.LIDO)
                            .count();

                    long paginasLidas = sagasDoAutor.stream()
                            .flatMap(s -> s.getLivros().stream())
                            .mapToLong(l -> l.getPaginasLidas() != null ? l.getPaginasLidas() : 0L)
                            .sum();

                    return new AutorSagaResumo(
                            autor.getId().toString(),
                            autor.getNome(),
                            sagasDoAutor.size(),
                            livrosLidos,
                            paginasLidas
                    );
                })
                .sorted(Comparator.comparingLong(AutorSagaResumo::totalPaginasEmSagas).reversed())
                .toList();
    }
}
