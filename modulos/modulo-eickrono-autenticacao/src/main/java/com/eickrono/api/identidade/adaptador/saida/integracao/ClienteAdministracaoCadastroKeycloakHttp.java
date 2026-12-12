package com.eickrono.api.identidade.adaptador.saida.integracao;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.CONFLICT;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoVinculosSociaisKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.DerivacaoSenhaKeycloak;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.adaptador.saida.integracao.CadastroInternoKeycloakProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Component
@Profile("!test")
public class ClienteAdministracaoCadastroKeycloakHttp
        implements ClienteAdministracaoCadastroKeycloak, ClienteAdministracaoVinculosSociaisKeycloak {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClienteAdministracaoCadastroKeycloakHttp.class);
    private static final DefaultResponseErrorHandler NO_OP_ERROR_HANDLER = new NoOpResponseErrorHandler();
    private static final String ATRIBUTO_DATA_NASCIMENTO = "data_nascimento";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final CadastroInternoKeycloakProperties properties;

    public ClienteAdministracaoCadastroKeycloakHttp(final RestTemplateBuilder restTemplateBuilder,
                                                    final ObjectMapper objectMapper,
                                                    final CadastroInternoKeycloakProperties properties) {
        this.properties = Objects.requireNonNull(properties, "properties é obrigatório");
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(this.properties.getTimeout())
                .setReadTimeout(this.properties.getTimeout())
                .errorHandler(NO_OP_ERROR_HANDLER)
                .build();
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper é obrigatório");
    }

    @Override
    public CadastroKeycloakProvisionado criarUsuarioPendente(final String nomeCompleto,
                                                             final String emailPrincipal,
                                                             final String senhaPura) {
        return criarUsuarioPendente(nomeCompleto, emailPrincipal, emailPrincipal, senhaPura);
    }

    @Override
    public CadastroKeycloakProvisionado criarUsuarioPendente(final String nomeCompleto,
                                                             final String usuarioAutenticacao,
                                                             final String emailPrincipal,
                                                             final String senhaPura) {
        String usuarioNormalizado = Objects.requireNonNull(usuarioAutenticacao, "usuarioAutenticacao é obrigatório").trim();
        String emailNormalizado = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório").trim();
        if (!StringUtils.hasText(usuarioNormalizado) || !StringUtils.hasText(emailNormalizado)) {
            throw new IllegalArgumentException("usuarioAutenticacao e emailPrincipal são obrigatórios.");
        }
        Objects.requireNonNull(senhaPura, "senhaPura é obrigatória");
        String accessToken = obterAccessTokenAdministrador();
        DadosNomeUsuario dadosNome = DadosNomeUsuario.de(nomeCompleto);
        ObjectNode requisicao = objectMapper.createObjectNode();
        requisicao.put("username", usuarioNormalizado);
        requisicao.put("email", emailNormalizado);
        requisicao.put("firstName", dadosNome.primeiroNome());
        requisicao.put("lastName", dadosNome.sobrenome());
        requisicao.put("enabled", false);
        requisicao.put("emailVerified", false);

        ResponseEntity<String> createResponse = restTemplate.exchange(
                URI.create(urlUsuarios()),
                HttpMethod.POST,
                new HttpEntity<>(requisicao, cabecalhosJson(accessToken)),
                String.class
        );
        if (createResponse.getStatusCode().value() == CONFLICT.value()) {
            throw new ResponseStatusException(CONFLICT, "Já existe um usuário de autenticação com o e-mail informado.");
        }
        if (!createResponse.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível criar o usuário pendente no servidor de autorização.");
        }

        String userId = extrairUserId(createResponse, accessToken, usuarioNormalizado);
        JsonNode usuarioCriado = consultarUsuario(accessToken, userId);
        validarUsuarioPendenteCriado(usuarioCriado, usuarioNormalizado, emailNormalizado);
        try {
            long createdTimestamp = obterCreatedTimestamp(usuarioCriado);

            resetarSenha(
                    accessToken,
                    userId,
                    DerivacaoSenhaKeycloak.derivar(senhaPura, createdTimestamp, properties.getPasswordPepper())
            );

            ObjectNode atualizacao = usuarioCriado.deepCopy();
            atualizacao.put("enabled", false);
            atualizacao.put("emailVerified", false);
            atualizarUsuario(accessToken, userId, atualizacao);
        } catch (RuntimeException falhaProvisionamento) {
            try {
                removerUsuario(accessToken, userId);
            } catch (RuntimeException falhaLimpeza) {
                falhaProvisionamento.addSuppressed(falhaLimpeza);
            }
            throw traduzirFalhaProvisionamento(falhaProvisionamento);
        }

        return new CadastroKeycloakProvisionado(userId, emailNormalizado, nomeCompleto);
    }

    private void validarUsuarioPendenteCriado(final JsonNode usuario,
                                              final String usuarioAutenticacao,
                                              final String emailPrincipal) {
        JsonNode usuarioRetornado = usuario.get("username");
        JsonNode emailRetornado = usuario.get("email");
        JsonNode habilitado = usuario.get("enabled");
        JsonNode emailVerificado = usuario.get("emailVerified");
        if (usuarioRetornado == null || !usuarioRetornado.isTextual()
                || !usuarioAutenticacao.equalsIgnoreCase(usuarioRetornado.asText().trim())
                || emailRetornado == null || !emailRetornado.isTextual()
                || !emailPrincipal.equalsIgnoreCase(emailRetornado.asText().trim())
                || habilitado == null || !habilitado.isBoolean() || habilitado.asBoolean()
                || emailVerificado == null || !emailVerificado.isBoolean() || emailVerificado.asBoolean()) {
            throw erroGenerico("O Keycloak não confirmou a identidade da conta pendente criada.");
        }
    }

    @Override
    public void confirmarEmailEAtivarUsuario(final String subjectRemoto,
                                             final String nomeCompleto,
                                             final LocalDate dataNascimento) {
        String accessToken = obterAccessTokenAdministrador();
        JsonNode usuario = consultarUsuario(accessToken, subjectRemoto);
        ObjectNode atualizacao = usuario.deepCopy();
        DadosNomeUsuario dadosNome = DadosNomeUsuario.de(nomeCompleto);
        atualizacao.put("enabled", true);
        atualizacao.put("emailVerified", true);
        atualizacao.put("firstName", dadosNome.primeiroNome());
        atualizacao.put("lastName", dadosNome.sobrenome());
        if (dataNascimento != null) {
            ObjectNode atributos = garantirObjeto(atualizacao, "attributes");
            atributos.set(ATRIBUTO_DATA_NASCIMENTO, arrayComValor(dataNascimento.toString()));
        }
        atualizarUsuario(accessToken, subjectRemoto, atualizacao);
    }

    @Override
    public void removerUsuarioPendente(final String subjectRemoto) {
        String userId = Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        String accessToken = obterAccessTokenAdministrador();
        Optional<JsonNode> usuario = buscarUsuarioSeExistir(accessToken, userId);
        if (usuario.isEmpty()) {
            return;
        }
        JsonNode dadosUsuario = usuario.orElseThrow();
        JsonNode habilitado = dadosUsuario.get("enabled");
        JsonNode emailVerificado = dadosUsuario.get("emailVerified");
        if (habilitado == null || !habilitado.isBoolean()
                || emailVerificado == null || !emailVerificado.isBoolean()) {
            throw erroGenerico("O Keycloak retornou o estado da conta pendente em formato inválido.");
        }
        if (habilitado.asBoolean() || emailVerificado.asBoolean()) {
            throw new ResponseStatusException(CONFLICT, "A conta já foi ativada ou confirmou o e-mail.");
        }
        removerUsuario(accessToken, userId);
    }

    private void removerUsuario(final String accessToken, final String subjectRemoto) {
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(subjectRemoto)),
                HttpMethod.DELETE,
                new HttpEntity<>(cabecalhosJson(accessToken)),
                String.class
        );
        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
            return;
        }
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível remover o usuário pendente no servidor de autorização.");
        }
    }

    @Override
    public Optional<UsuarioCadastroKeycloakExistente> buscarUsuarioPorEmail(final String emailPrincipal) {
        String emailNormalizado = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório").trim();
        if (emailNormalizado.isBlank()) {
            return Optional.empty();
        }
        String accessToken = obterAccessTokenAdministrador();
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuarios() + "?email="
                        + UriUtils.encodeQueryParam(emailNormalizado, StandardCharsets.UTF_8) + "&exact=true"),
                HttpMethod.GET,
                new HttpEntity<>(cabecalhosJson(accessToken)),
                String.class
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível consultar o usuário por e-mail no servidor de autorização.");
        }
        try {
            JsonNode lista = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "[]"));
            if (lista == null || !lista.isArray()) {
                throw erroGenerico("O Keycloak retornou usuários em formato inválido.");
            }
            if (lista.isEmpty()) {
                return Optional.empty();
            }
            if (lista.size() > 1) {
                throw erroGenerico("A consulta por e-mail retornou mais de um usuário.");
            }
            JsonNode usuario = lista.get(0);
            if (usuario == null || !usuario.isObject()) {
                throw erroGenerico("O Keycloak retornou um usuário em formato inválido.");
            }
            JsonNode subjectRemoto = usuario.get("id");
            if (subjectRemoto == null || !subjectRemoto.isTextual() || !StringUtils.hasText(subjectRemoto.asText())) {
                throw erroGenerico("O usuário consultado no Keycloak não possui identificador válido.");
            }
            JsonNode email = usuario.get("email");
            JsonNode emailVerificado = usuario.get("emailVerified");
            JsonNode habilitado = usuario.get("enabled");
            JsonNode createdTimestamp = usuario.get("createdTimestamp");
            if (email == null || !email.isTextual() || !StringUtils.hasText(email.asText())
                    || (emailVerificado != null && !emailVerificado.isNull() && !emailVerificado.isBoolean())
                    || (habilitado != null && !habilitado.isNull() && !habilitado.isBoolean())
                    || (createdTimestamp != null && !createdTimestamp.isNull()
                    && (!createdTimestamp.isIntegralNumber() || !createdTimestamp.canConvertToLong()
                    || createdTimestamp.asLong() < 0L))) {
                throw erroGenerico("O Keycloak retornou dados do usuário em formato inválido.");
            }
            String emailRetornado = email.asText().trim();
            if (!emailNormalizado.equalsIgnoreCase(emailRetornado)) {
                throw erroGenerico("O Keycloak retornou um usuário diferente do e-mail consultado.");
            }
            return Optional.of(new UsuarioCadastroKeycloakExistente(
                    subjectRemoto.asText(),
                    emailRetornado,
                    emailVerificado != null && !emailVerificado.isNull() && emailVerificado.asBoolean(),
                    habilitado != null && !habilitado.isNull() && habilitado.asBoolean(),
                    createdTimestamp == null || createdTimestamp.isNull() ? 0L : createdTimestamp.asLong()
            ));
        } catch (JsonProcessingException ex) {
            throw erroGenerico("Falha ao interpretar o usuário consultado por e-mail.", ex);
        }
    }

    @Override
    public void vincularIdentidadeFederada(final String subjectRemoto,
                                           final IdentidadeFederadaKeycloak identidadeFederada) {
        String accessToken = obterAccessTokenAdministrador();
        String userId = Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        IdentidadeFederadaKeycloak identidade = Objects.requireNonNull(
                identidadeFederada, "identidadeFederada é obrigatória");
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("identityProvider", identidade.provedor().getAliasApi());
        payload.put("userId", identidade.identificadorCanonico());
        if (textoOuNulo(identidade.nomeUsuarioExterno()) != null) {
            payload.put("userName", identidade.nomeUsuarioExterno());
        }

        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(userId) + "/federated-identity/" + identidade.provedor().getAliasApi()),
                HttpMethod.POST,
                new HttpEntity<>(payload, cabecalhosJson(accessToken)),
                String.class
        );
        if (response.getStatusCode().value() == CONFLICT.value() && identidadeFederadaJaAssociada(userId, identidade)) {
            return;
        }
        if (response.getStatusCode().value() == HttpStatus.NO_CONTENT.value()) {
            return;
        }
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível vincular a identidade federada ao usuário.");
        }
    }

    @Override
    public void redefinirSenha(final String subjectRemoto, final String senhaPura) {
        String accessToken = obterAccessTokenAdministrador();
        String userId = Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        JsonNode usuario = consultarUsuario(accessToken, userId);
        long createdTimestamp = obterCreatedTimestamp(usuario);
        resetarSenha(
                accessToken,
                userId,
                DerivacaoSenhaKeycloak.derivar(senhaPura, createdTimestamp, properties.getPasswordPepper())
        );
    }

    @Override
    public void encerrarSessoesUsuario(final String subjectRemoto) {
        String userId = Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        encerrarSessoes(obterAccessTokenAdministrador(), userId);
    }

    private void encerrarSessoes(final String accessToken, final String userId) {
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(userId) + "/logout"),
                HttpMethod.POST,
                new HttpEntity<>(cabecalhosJson(accessToken)),
                String.class
        );
        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
            return;
        }
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível encerrar as sessões do usuário no servidor de autorização.");
        }
    }

    @Override
    public List<IdentidadeFederadaKeycloak> listarIdentidadesFederadas(final String subjectRemoto) {
        String accessToken = obterAccessTokenAdministrador();
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(subjectRemoto) + "/federated-identity"),
                HttpMethod.GET,
                new HttpEntity<>(cabecalhosJson(accessToken)),
                String.class
        );
        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
            throw erroGenerico("Usuário autenticado não encontrado no Keycloak para consulta de vínculos sociais.");
        }
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível consultar as identidades federadas do usuário.");
        }
        try {
            JsonNode lista = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "[]"));
            if (lista == null || !lista.isArray()) {
                throw erroGenerico("O Keycloak retornou identidades federadas em formato inválido.");
            }
            List<IdentidadeFederadaKeycloak> identidades = new ArrayList<>();
            for (JsonNode item : lista) {
                if (item == null || !item.isObject()) {
                    throw erroGenerico("O Keycloak retornou uma identidade federada em formato inválido.");
                }
                JsonNode aliasProvedor = item.get("identityProvider");
                JsonNode identificadorExterno = item.get("userId");
                JsonNode nomeUsuarioExterno = item.get("userName");
                if ((aliasProvedor != null && !aliasProvedor.isNull() && !aliasProvedor.isTextual())
                        || (identificadorExterno != null && !identificadorExterno.isNull()
                        && !identificadorExterno.isTextual())
                        || (nomeUsuarioExterno != null && !nomeUsuarioExterno.isNull()
                        && !nomeUsuarioExterno.isTextual())) {
                    throw erroGenerico("O Keycloak retornou campos de identidade federada em formato inválido.");
                }
                String alias = aliasProvedor == null || aliasProvedor.isNull() ? null : aliasProvedor.asText();
                Optional<ProvedorVinculoSocial> provedor = ProvedorVinculoSocial.fromAlias(alias);
                if (provedor.isEmpty()) {
                    continue;
                }
                String idExterno = textoOuNulo(identificadorExterno == null || identificadorExterno.isNull()
                        ? null : identificadorExterno.asText());
                String nomeUsuario = textoOuNulo(nomeUsuarioExterno == null || nomeUsuarioExterno.isNull()
                        ? null : nomeUsuarioExterno.asText());
                if (idExterno == null && nomeUsuario == null) {
                    throw erroGenerico("O Keycloak retornou uma identidade federada sem identificador.");
                }
                identidades.add(new IdentidadeFederadaKeycloak(provedor.orElseThrow(), idExterno, nomeUsuario));
            }
            return identidades;
        } catch (JsonProcessingException ex) {
            throw erroGenerico("Falha ao interpretar as identidades federadas retornadas pelo Keycloak.", ex);
        }
    }

    @Override
    public void removerIdentidadeFederada(final String subjectRemoto, final ProvedorVinculoSocial provedor) {
        String accessToken = obterAccessTokenAdministrador();
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(subjectRemoto) + "/federated-identity/"
                        + Objects.requireNonNull(provedor, "provedor é obrigatório").getAliasApi()),
                HttpMethod.DELETE,
                new HttpEntity<>(cabecalhosJson(accessToken)),
                String.class
        );
        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()
                || response.getStatusCode().value() == HttpStatus.NO_CONTENT.value()) {
            return;
        }
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível remover a identidade federada do usuário.");
        }
    }

    private String obterAccessTokenAdministrador() {
        if (!StringUtils.hasText(properties.getClientSecret())) {
            throw new IllegalStateException("Segredo do cliente de administração do Keycloak é obrigatório.");
        }
        LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlTokenAdministrador()),
                HttpMethod.POST,
                new HttpEntity<>(form, headers),
                String.class
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível autenticar o cliente administrador do Keycloak.");
        }
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "{}"));
            JsonNode accessToken = payload == null ? null : payload.get("access_token");
            if (accessToken == null || !accessToken.isTextual() || !StringUtils.hasText(accessToken.asText())) {
                throw erroGenerico("Falha ao interpretar o token administrativo do Keycloak.");
            }
            return accessToken.asText();
        } catch (JsonProcessingException ex) {
            throw erroGenerico("Falha ao interpretar o token administrativo do Keycloak.", ex);
        }
    }

    private JsonNode consultarUsuario(final String accessToken, final String userId) {
        return buscarUsuarioSeExistir(accessToken, userId)
                .orElseThrow(() -> erroGenerico("Não foi possível consultar o usuário pendente no servidor de autorização."));
    }

    private long obterCreatedTimestamp(final JsonNode usuario) {
        JsonNode createdTimestamp = usuario.get("createdTimestamp");
        if (createdTimestamp == null || !createdTimestamp.isIntegralNumber()
                || !createdTimestamp.canConvertToLong() || createdTimestamp.asLong() <= 0L) {
            throw erroGenerico("O Keycloak não retornou um createdTimestamp válido para o usuário.");
        }
        return createdTimestamp.asLong();
    }

    private Optional<JsonNode> buscarUsuarioSeExistir(final String accessToken, final String userId) {
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(userId)),
                HttpMethod.GET,
                new HttpEntity<>(cabecalhosJson(accessToken)),
                String.class
        );
        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
            return Optional.empty();
        }
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível consultar o usuário pendente no servidor de autorização.");
        }
        try {
            JsonNode usuario = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "{}"));
            if (usuario == null || !usuario.isObject()) {
                throw erroGenerico("O Keycloak retornou o usuário em formato inválido.");
            }
            JsonNode id = usuario.get("id");
            if (id == null || !id.isTextual() || !userId.equals(id.asText())) {
                throw erroGenerico("O Keycloak retornou um usuário diferente do ID consultado.");
            }
            return Optional.of(usuario);
        } catch (JsonProcessingException ex) {
            throw erroGenerico("Falha ao interpretar o usuário retornado pelo Keycloak.", ex);
        }
    }

    private void resetarSenha(final String accessToken, final String userId, final String senhaDerivada) {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("type", "password");
        payload.put("temporary", false);
        payload.put("value", senhaDerivada);
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(userId) + "/reset-password"),
                HttpMethod.PUT,
                new HttpEntity<>(payload, cabecalhosJson(accessToken)),
                String.class
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível definir a senha inicial do usuário pendente.");
        }
    }

    private void atualizarUsuario(final String accessToken, final String userId, final JsonNode payload) {
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuario(userId)),
                HttpMethod.PUT,
                new HttpEntity<>(payload, cabecalhosJson(accessToken)),
                String.class
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível atualizar o usuário no servidor de autorização.");
        }
    }

    private HttpHeaders cabecalhosJson(final String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(Objects.requireNonNull(accessToken, "accessToken é obrigatório"));
        return headers;
    }

    private ObjectNode garantirObjeto(final ObjectNode noPai, final String nomeCampo) {
        JsonNode atual = noPai.get(nomeCampo);
        if (atual instanceof ObjectNode objeto) {
            return objeto;
        }
        ObjectNode criado = objectMapper.createObjectNode();
        noPai.set(nomeCampo, criado);
        return criado;
    }

    private ArrayNode arrayComValor(final String valor) {
        ArrayNode valores = objectMapper.createArrayNode();
        valores.add(valor);
        return valores;
    }

    private String extrairUserId(final ResponseEntity<String> response,
                                 final String accessToken,
                                 final String usuarioAutenticacao) {
        List<String> locations = response.getHeaders().get(HttpHeaders.LOCATION);
        if (locations != null && !locations.isEmpty()) {
            try {
                URI location = URI.create(locations.getFirst());
                String caminho = location.getPath();
                String prefixo = URI.create(urlUsuarios()).getPath() + "/";
                if (caminho != null && caminho.startsWith(prefixo)) {
                    String userId = caminho.substring(prefixo.length());
                    if (StringUtils.hasText(userId) && !userId.contains("/")) {
                        return userId;
                    }
                }
            } catch (IllegalArgumentException ignored) {
                LOGGER.debug("Location do usuário Keycloak inválida; tentando recuperar o ID pelo corpo ou username", ignored);
            }
        }

        String userId = null;
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "{}"));
            JsonNode id = payload == null ? null : payload.get("id");
            if (id != null && id.isTextual() && StringUtils.hasText(id.asText())) {
                userId = id.asText().trim();
            }
        } catch (JsonProcessingException ignored) {
            LOGGER.debug("Corpo da resposta Keycloak inválido; tentando recuperar o ID pelo username", ignored);
        }
        if (StringUtils.hasText(userId)) {
            return userId;
        }
        return buscarUserIdPorNomeUsuario(accessToken, usuarioAutenticacao)
                .orElseThrow(() -> erroGenerico("O Keycloak não retornou o identificador do usuário recém-criado."));
    }

    private Optional<String> buscarUserIdPorNomeUsuario(final String accessToken, final String usuarioAutenticacao) {
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(urlUsuarios() + "?username="
                        + UriUtils.encodeQueryParam(usuarioAutenticacao, StandardCharsets.UTF_8) + "&exact=true"),
                HttpMethod.GET,
                new HttpEntity<>(cabecalhosJson(accessToken)),
                String.class
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw erroGenerico("Não foi possível localizar o usuário recém-criado no servidor de autorização.");
        }
        try {
            JsonNode lista = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "[]"));
            if (lista == null || !lista.isArray()) {
                throw erroGenerico("O Keycloak retornou usuários em formato inválido.");
            }
            if (lista.isEmpty()) {
                return Optional.empty();
            }
            if (lista.size() > 1) {
                throw erroGenerico("A busca pelo usuário recém-criado retornou resultados ambíguos.");
            }
            JsonNode usuario = lista.get(0);
            if (usuario == null || !usuario.isObject()) {
                throw erroGenerico("O Keycloak retornou um usuário em formato inválido.");
            }
            JsonNode nomeEncontrado = usuario.get("username");
            JsonNode userId = usuario.get("id");
            if (nomeEncontrado == null || !nomeEncontrado.isTextual()
                    || userId == null || !userId.isTextual()
                    || !StringUtils.hasText(nomeEncontrado.asText()) || !StringUtils.hasText(userId.asText())) {
                throw erroGenerico("O Keycloak retornou dados incompletos do usuário recém-criado.");
            }
            return usuarioAutenticacao.equalsIgnoreCase(nomeEncontrado.asText().trim())
                    ? Optional.of(userId.asText().trim())
                    : Optional.empty();
        } catch (JsonProcessingException ex) {
            throw erroGenerico("Falha ao interpretar o usuário recém-criado no Keycloak.", ex);
        }
    }

    private String urlTokenAdministrador() {
        return properties.getUrlBase()
                + "/realms/" + properties.getAdminRealm()
                + "/protocol/openid-connect/token";
    }

    private String urlUsuarios() {
        return properties.getUrlBase() + "/admin/realms/" + properties.getRealm() + "/users";
    }

    private String urlUsuario(final String userId) {
        String id = Objects.requireNonNull(userId, "userId é obrigatório");
        if (!StringUtils.hasText(id)) {
            throw new IllegalArgumentException("userId é obrigatório");
        }
        return urlUsuarios() + "/" + UriUtils.encodePathSegment(id, StandardCharsets.UTF_8);
    }

    private String textoOuNulo(final String valor) {
        if (!StringUtils.hasText(valor)) {
            return null;
        }
        return valor.trim();
    }

    private boolean identidadeFederadaJaAssociada(final String subjectRemoto,
                                                  final IdentidadeFederadaKeycloak identidade) {
        return listarIdentidadesFederadas(subjectRemoto).stream().anyMatch(atual ->
                atual.provedor() == identidade.provedor()
                        && Objects.equals(atual.identificadorExterno(), identidade.identificadorExterno())
                        && Objects.equals(textoOuNulo(atual.nomeUsuarioExterno()), textoOuNulo(identidade.nomeUsuarioExterno())));
    }

    private ResponseStatusException erroGenerico(final String mensagem) {
        return new ResponseStatusException(BAD_GATEWAY, mensagem);
    }

    private ResponseStatusException erroGenerico(final String mensagem, final Exception ex) {
        return new ResponseStatusException(BAD_GATEWAY, mensagem, ex);
    }

    private ResponseStatusException traduzirFalhaProvisionamento(final RuntimeException causa) {
        if (causa instanceof ResponseStatusException falhaComStatus) {
            return new ResponseStatusException(falhaComStatus.getStatusCode(), falhaComStatus.getReason(), causa);
        }
        return new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Não foi possível concluir o provisionamento do usuário pendente.",
                causa
        );
    }

    private record DadosNomeUsuario(String primeiroNome, String sobrenome) {
        private static DadosNomeUsuario de(final String nomeCompleto) {
            String nomeNormalizado = Objects.requireNonNull(nomeCompleto, "nomeCompleto é obrigatório").trim();
            if (nomeNormalizado.isBlank()) {
                throw new IllegalArgumentException("nomeCompleto é obrigatório");
            }
            int indiceSeparador = nomeNormalizado.indexOf(' ');
            if (indiceSeparador < 0) {
                return new DadosNomeUsuario(nomeNormalizado, nomeNormalizado);
            }
            String primeiroNome = nomeNormalizado.substring(0, indiceSeparador).trim();
            String sobrenome = nomeNormalizado.substring(indiceSeparador + 1).trim();
            if (sobrenome.isBlank()) {
                sobrenome = primeiroNome;
            }
            return new DadosNomeUsuario(primeiroNome, sobrenome);
        }
    }

    private static final class NoOpResponseErrorHandler extends DefaultResponseErrorHandler {
        @Override
        public boolean hasError(@NonNull final ClientHttpResponse response) {
            return false;
        }
    }

}
