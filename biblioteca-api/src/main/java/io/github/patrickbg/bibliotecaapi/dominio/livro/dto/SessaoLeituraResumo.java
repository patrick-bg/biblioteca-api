package io.github.patrickbg.bibliotecaapi.dominio.livro.dto;

import java.time.LocalDate;
import java.util.UUID;

public record SessaoLeituraResumo(
        UUID id,
        LocalDate dataLeitura,
        Integer paginaInicial,
        Integer paginaFinal,
        Integer paginasLidasSessao,
        String comentario
) {
}
