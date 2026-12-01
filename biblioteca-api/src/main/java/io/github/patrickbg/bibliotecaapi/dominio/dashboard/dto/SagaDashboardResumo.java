package io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto;

import java.util.UUID;

public record SagaDashboardResumo(
        UUID sagaId,
        String nomeSaga,
        String nomeAutor,
        Long livrosCadastrados,
        Long livrosLidos,
        Long totalPaginas,
        Long paginasLidas,
        Double percentualConcluido
) {
    public SagaDashboardResumo(
            UUID sagaId,
            String nomeSaga,
            String nomeAutor,
            Integer totalLivrosPrevistos,
            Long livrosCadastrados,
            Long livrosLidos,
            Long totalPaginas,
            Long paginasLidas
    ) {
        this(
                sagaId,
                nomeSaga,
                nomeAutor,
                livrosCadastrados,
                livrosLidos,
                totalPaginas,
                paginasLidas,
                calcularPercentual(totalLivrosPrevistos, livrosCadastrados, livrosLidos)
        );
    }

    private static Double calcularPercentual(Integer previstos, Long cadastrados, Long lidos) {
        double divisor = (previstos != null && previstos > 0) ? previstos : (cadastrados != null ? cadastrados : 0);
        if (divisor <= 0 || lidos == null) {
            return 0.0;
        }
        double pct = (lidos / divisor) * 100.0;
        return Math.round(pct * 100.0) / 100.0;
    }
}
