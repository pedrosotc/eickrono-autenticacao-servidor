package com.eickrono.api.identidade.adaptador.saida.serializacao;

import com.eickrono.api.identidade.aplicacao.modelo.ProvisionamentoPerfilSistemaProdutoRequestPayload;
import com.eickrono.api.identidade.aplicacao.porta.saida.SerializarProvisionamentoPerfilSistemaPortaSaida;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** Serializa o contrato de provisionamento usando o Jackson configurado pela aplicação. */
@Component
public final class SerializarProvisionamentoPerfilSistemaJacksonAdaptador
        implements SerializarProvisionamentoPerfilSistemaPortaSaida {

    private final ObjectMapper objectMapper;

    /**
     * Cria o adaptador com o serializador Jackson gerenciado pela infraestrutura.
     *
     * @param objectMapper configuração Jackson usada pela aplicação.
     */
    public SerializarProvisionamentoPerfilSistemaJacksonAdaptador(final ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper e obrigatorio");
    }

    /**
     * Serializa o payload sem alterar o formato persistido pela pendência.
     *
     * @param payload dados do provisionamento.
     * @return representação JSON do payload.
     * @throws IllegalStateException quando Jackson não consegue serializar o payload.
     */
    @Override
    public String serializar(final ProvisionamentoPerfilSistemaProdutoRequestPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(
                    "Nao foi possivel serializar a pendencia de provisionamento do produto.",
                    ex
            );
        }
    }
}
