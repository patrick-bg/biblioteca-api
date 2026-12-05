package io.github.patrickbg.bibliotecaapi.dominio.livro.dto;

import io.github.patrickbg.bibliotecaapi.dominio.livro.model.StatusLivro;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.YearMonth;

public record AtualizacaoLeituraForm(
        @NotNull(message = "Informe a página atual.")
        @Min(value = 0, message = "A página lida não pode ser negativa.")
        Integer paginasLidas,
        StatusLivro status,
        @DecimalMin(value = "0.0", message = "A nota mínima é 0.")
        @DecimalMax(value = "5.0", message = "A nota máxima é 5.")
        BigDecimal nota,
        YearMonth lidoEm,
        String resenha

) {
}
