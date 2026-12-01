package io.github.patrickbg.bibliotecaapi.dominio.saga.dto;

import java.util.List;

public record SagaDetalhes(
        String id,
        String nome,
        Integer livrosPrevistos,
        String autorNome,
        String autorId,
        List<LivroResumoSaga> livros
) {
}
