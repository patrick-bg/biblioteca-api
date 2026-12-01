package io.github.patrickbg.bibliotecaapi.dominio.saga.dto;

import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;

import java.util.UUID;

public record LivroResumoSaga(
        UUID id,
        String titulo,
        Integer volumeSaga,
        String urlCapa,
        StatusLivro status
) {
}
