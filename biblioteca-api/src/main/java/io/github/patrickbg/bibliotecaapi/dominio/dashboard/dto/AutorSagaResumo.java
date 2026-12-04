package io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto;

public record AutorSagaResumo(
        String autorId,
        String autorNome,
        long quantidadeSagas,
        long livrosEmSagasLidos,
        long totalPaginasEmSagas
) {
}
