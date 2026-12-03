package io.github.patrickbg.bibliotecaapi.dominio.saga.dto;

import javax.crypto.Mac;
import java.util.UUID;

public record SagaListagemResumo(
        UUID id,
        String nome,
        String urlCapa,
        Integer livrosPrevistos,
        Long livrosCadastrados,
        Long livrosLidos,
        Long totalPaginas,
        String statusLeitura,
        Double notaMedia,
        String autorNome,
        UUID autorId
) {
    public SagaListagemResumo(
        UUID id,
        String nome,
        String urlCapa,
        Integer livrosPrevistos,
        UUID autorId,
        String autorNome,
        Long livrosCadastrados,
        Long livrosLidos,
        Long livrosEmLeitura,
        Long totalPaginas,
        Double notaMedia
    ){
        this(
                id,
                nome,
                urlCapa,
                livrosPrevistos,
                livrosCadastrados,
                livrosLidos,
                totalPaginas,
                calcularStatus(livrosPrevistos, livrosCadastrados, livrosLidos, livrosEmLeitura),
                notaMedia != null ? Math.round(notaMedia * 10.0) / 10.0 : null,
                autorNome,
                autorId
        );
    }

    private static String calcularStatus(Integer previstos, Long cadastrados, Long lidos, Long lendo){
        long qtdLidos = lidos != null ? lidos : 0L;
        long qtdLendo = lendo != null ? lendo : 0L;
        long meta = (previstos != null && previstos > 0) ? previstos : (cadastrados != null ? cadastrados : 0L);

        if(qtdLidos == 0 && qtdLendo == 0){
            return "NÃO INICIADA";
        }
        if(meta > 0 && qtdLidos >= meta){
            return "FINALIZADA";
        }
        return "LENDO";

    }
}
