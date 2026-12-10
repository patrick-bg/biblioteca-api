package io.github.patrickbg.bibliotecaapi.dominio.citacao.dto;

import java.util.UUID;

public record CitacaoResumo(
        UUID id,
        String texto,
        Integer pagina,
        UUID livroId,
        String livroTitulo
) {
}
