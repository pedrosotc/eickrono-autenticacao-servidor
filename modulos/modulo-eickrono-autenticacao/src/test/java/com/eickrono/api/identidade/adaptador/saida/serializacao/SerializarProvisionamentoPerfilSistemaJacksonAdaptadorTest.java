package com.eickrono.api.identidade.adaptador.saida.serializacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.ProvisionamentoPerfilSistemaProdutoRequestPayload;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SerializarProvisionamentoPerfilSistemaJacksonAdaptadorTest {

    @Mock
    private ObjectMapper objectMapper;

    @Test
    void devePreservarContextoQuandoFalhaSerializacao() throws JsonProcessingException {
        JsonProcessingException falhaJackson = JsonMappingException.fromUnexpectedIOE(new IOException("falha"));
        when(objectMapper.writeValueAsString(any())).thenThrow(falhaJackson);
        SerializarProvisionamentoPerfilSistemaJacksonAdaptador adaptador =
                new SerializarProvisionamentoPerfilSistemaJacksonAdaptador(objectMapper);

        IllegalStateException falha = assertThrows(
                IllegalStateException.class,
                () -> adaptador.serializar(new ProvisionamentoPerfilSistemaProdutoRequestPayload(
                        77L,
                        "cadastro",
                        "sub",
                        "FISICA",
                        "Ana Souza",
                        null,
                        "ana.souza",
                        null,
                        null,
                        null,
                        "ana@example.com",
                        "+5511999999999",
                        "SMS"
                ))
        );

        assertThat(falha)
                .hasMessage("Nao foi possivel serializar a pendencia de provisionamento do produto.");
        assertThat(falha.getCause()).isSameAs(falhaJackson);
    }
}
