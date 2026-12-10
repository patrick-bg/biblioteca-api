package io.github.patrickbg.bibliotecaapi.dominio.citacao.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record NovaCitacaoForm(
        @NotBlank(message = "Informe o texto da citação.")
        String texto,

        @Min(value = 1, message = "A página deve ser maior que zero.")
        Integer pagina
) {
}
