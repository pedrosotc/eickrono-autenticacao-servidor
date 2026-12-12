package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.atestacao;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DesafioAtestacaoApiResposta(
        String identificadorDesafio,
        String desafioBase64,
        OffsetDateTime expiraEm,
        String operacao,
        String plataforma,
        String provedorEsperado,
        String numeroProjetoNuvemAndroid
) {
}
