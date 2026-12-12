package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoIntegracaoInterna;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Component
public final class ValidadorChamadaInterna {

    private static final Logger LOGGER = LoggerFactory.getLogger(ValidadorChamadaInterna.class);

    private final String segredoInternoEsperado;

    /**
     * Cria o validador com a política já convertida pela infraestrutura.
     *
     * @param configuracao valor imutável do segredo interno.
     */
    public ValidadorChamadaInterna(final ConfiguracaoIntegracaoInterna configuracao) {
        ConfiguracaoIntegracaoInterna valores = Objects.requireNonNull(
                configuracao, "configuracao é obrigatória");
        this.segredoInternoEsperado = Objects.requireNonNull(
                valores.segredo(),
                "integracao.interna.segredo é obrigatório");
    }

    /**
     * Confirma o segredo do cabeçalho e o único cliente autorizado para a operação.
     *
     * @param segredoInformado segredo recebido no cabeçalho da chamada.
     * @param jwt token que identifica o cliente interno chamador.
     * @param componente nome do endpoint usado em mensagens de auditoria.
     * @param clientePermitido identificador do único cliente autorizado.
     */
    public void validar(final String segredoInformado,
                        final Jwt jwt,
                        final String componente,
                        final String clientePermitido) {
        validar(segredoInformado, jwt, componente, Set.of(Objects.requireNonNull(
                clientePermitido, "clientePermitido é obrigatório")));
    }

    /**
     * Confirma o segredo do cabeçalho e um conjunto específico de clientes autorizados.
     *
     * @param segredoInformado segredo recebido no cabeçalho da chamada.
     * @param jwt token que identifica o cliente interno chamador.
     * @param componente nome do endpoint usado em mensagens de auditoria.
     * @param clientesAutorizados identificadores autorizados para a operação.
     */
    public void validar(final String segredoInformado,
                        final Jwt jwt,
                        final String componente,
                        final Set<String> clientesAutorizados) {
        validarSegredo(segredoInformado, componente);
        validarCliente(jwt, componente, Set.copyOf(Objects.requireNonNull(
                clientesAutorizados, "clientesAutorizados é obrigatório")));
    }

    private void validarSegredo(final String segredoInformado, final String componente) {
        if (segredoInformado == null || !MessageDigest.isEqual(
                segredoInternoEsperado.getBytes(StandardCharsets.UTF_8),
                segredoInformado.getBytes(StandardCharsets.UTF_8))) {
            LOGGER.warn("Segredo interno invalido em {}.", componente);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Segredo interno invalido");
        }
    }

    private void validarCliente(final Jwt jwt,
                                final String componente,
                                final Set<String> clientesAutorizados) {
        if (jwt == null) {
            LOGGER.warn("JWT interno ausente em {}.", componente);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT interno obrigatorio");
        }
        String clienteChamador = extrairClienteChamador(jwt);
        if (!clientesAutorizados.contains(clienteChamador)) {
            LOGGER.warn("Cliente interno nao autorizado em {}.", componente);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cliente interno nao autorizado");
        }
    }

    private static String extrairClienteChamador(final Jwt jwt) {
        String azp = jwt.getClaimAsString("azp");
        if (StringUtils.hasText(azp)) {
            return azp;
        }
        String clientId = jwt.getClaimAsString("client_id");
        if (StringUtils.hasText(clientId)) {
            return clientId;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT interno sem identificacao do cliente chamador");
    }
}
