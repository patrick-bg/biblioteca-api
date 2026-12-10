package io.github.patrickbg.bibliotecaapi.dominio.autor.dto;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.GeneroAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.StatusAutor;
import io.github.patrickbg.bibliotecaapi.dominio.citacao.dto.CitacaoResumo;
import io.github.patrickbg.bibliotecaapi.dominio.dashboard.dto.LivroResumoCard;

import java.time.LocalDate;
import java.util.List;

public record AutorDetalhes(
        String id,
        String nome,
        LocalDate dataNascimento,
        LocalDate dataFalecimento,
        StatusAutor statusAutor,
        GeneroAutor generoAutor,
        String paisOrigem,
        String foto,
        List<LivroResumoCard> livros,
        List<CitacaoResumo> citacoes
) {
}
