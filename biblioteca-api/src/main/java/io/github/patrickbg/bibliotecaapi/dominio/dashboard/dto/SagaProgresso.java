package io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto;

public record SagaProgresso(
        String id,
        String nome,
        String autorNome,
        String urlCapa,
        long livrosCadastrados,
        long livrosLidos,
        Integer livrosPrevistos,
        long totalPaginas,
        long paginasLidas,
        double percentualConcluido,
        Double notaMedia
) {}
