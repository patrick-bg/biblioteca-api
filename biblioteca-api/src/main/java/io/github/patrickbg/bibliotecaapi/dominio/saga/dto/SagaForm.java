package io.github.patrickbg.bibliotecaapi.dominio.saga.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SagaForm(
        @NotBlank(message = "Campo obrigatório.")
        @Size(max = 100, message = "O nome da saga deve ter no máximo 100 caracteres.")
        String nome,

        @Positive(message = "A quantidade de livros previstos deve ser maior que zero.")
        Integer livrosPrevistos,

        UUID autorId
) {
}
