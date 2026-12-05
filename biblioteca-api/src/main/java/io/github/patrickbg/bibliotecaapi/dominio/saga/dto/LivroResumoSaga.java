package io.github.patrickbg.bibliotecaapi.dominio.saga.dto;

import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;

import java.math.BigDecimal;
import java.util.UUID;

public record LivroResumoSaga(
        UUID id,
        String titulo,
        Integer volumeSaga,
        String urlCapa,
        StatusLivro status,
        Integer paginasTotais,
        BigDecimal nota
) {
}
