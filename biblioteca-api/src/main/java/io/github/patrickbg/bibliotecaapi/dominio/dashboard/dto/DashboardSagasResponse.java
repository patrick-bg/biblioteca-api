package io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto;

import java.util.List;

public record DashboardSagasResponse(
        long totalSagas,
        long sagasFinalizadas,
        long sagasEmAndamento,
        SagaProgresso sagaMaisPaginas,
        SagaProgresso sagaMelhorAvaliada,
        List<SagaProgresso> progressoSagas,
        List<AutorSagaResumo> rankingAutoresSagas
) {
}
