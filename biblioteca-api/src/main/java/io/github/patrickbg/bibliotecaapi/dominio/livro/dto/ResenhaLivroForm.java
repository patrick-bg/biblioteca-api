package io.github.patrickbg.bibliotecaapi.dominio.livro.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.YearMonth;

public record ResenhaLivroForm(
        @DecimalMin("0.0") @DecimalMax("5.0")
        BigDecimal nota,
        YearMonth lidoEm,
        String resenha
) {
}
