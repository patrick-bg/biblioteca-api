package io.github.patrickbg.bibliotecaapi.dominio.livro.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record NovaSessaoLeituraForm(
        @NotNull(message = "Informe a data da leitura.")
        @PastOrPresent(message = "A data não pode ser no futuro.")
        LocalDate dataLeitura,

        @NotNull(message = "Informe a página onde parou.")
        @Min(value = 1, message = "A página deve ser maior que zero.")
        Integer paginaFinal,
        String comentario
) {
}
