package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.atestacao;

import com.eickrono.api.identidade.aplicacao.modelo.StatusValidacaoAtestacaoApp;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidacaoAtestacaoApiResposta(
        String identificadorDesafio,
        StatusValidacaoAtestacaoApp statusValidacao,
        String operacao,
        String plataforma,
        String provedorEsperado,
        OffsetDateTime criadoEm,
        OffsetDateTime expiraEm,
        OffsetDateTime geradoEm,
        boolean validacaoOficialExecutada,
        String resumoValidacaoOficial,
        String appRecognitionVerdict,
        String appLicensingVerdict,
        List<String> deviceRecognitionVerdict,
        String chaveId
) {

    public ValidacaoAtestacaoApiResposta {
        deviceRecognitionVerdict = deviceRecognitionVerdict == null
                ? null
                : Collections.unmodifiableList(new ArrayList<>(deviceRecognitionVerdict));
    }

}
