package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eickrono.api.identidade.infraestrutura.inicializacao.AplicacaoApiIdentidade;
import com.eickrono.api.identidade.support.InfraestruturaTesteIdentidade;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest(classes = AplicacaoApiIdentidade.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = InfraestruturaTesteIdentidade.Initializer.class)
class AtestacaoAppInternaControllerIT {

    private static final String SEGREDO_INTERNO = "local-internal-secret";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deveGerarDesafioInternoComSegredoValido() throws Exception {
        limparDesafios();
        mockMvc.perform(post("/identidade/atestacoes/interna/desafios")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .header("X-Eickrono-Client-Ip", "10.10.10.1")
                        .header("X-Eickrono-Client-User-Agent", "JUnit/MockMvc")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "operacao": "LOGIN",
                                  "plataforma": "ANDROID",
                                  "usuarioSub": "sub-teste",
                                  "pessoaIdPerfil": 99,
                                  "cadastroId": "6cc70d55-3f39-4e2f-8f11-df45f0e3b911",
                                  "registroDispositivoId": "b4db9c0d-7068-44ff-b54e-bfd0a2db470e"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.operacao").value("LOGIN"))
                .andExpect(jsonPath("$.plataforma").value("ANDROID"))
                .andExpect(jsonPath("$.provedorEsperado").value("GOOGLE_PLAY_INTEGRITY"))
                .andExpect(jsonPath("$.numeroProjetoNuvemAndroid").value("123456789"));

        Map<String, Object> desafioPersistido = jdbcTemplate.queryForMap("""
                SELECT ip_solicitante, user_agent_solicitante, usuario_sub,
                       pessoa_id_perfil, cadastro_id, registro_dispositivo_id
                FROM atestacoes_app_desafios
                """);
        assertThat(desafioPersistido)
                .containsEntry("ip_solicitante", "10.10.10.1")
                .containsEntry("user_agent_solicitante", "JUnit/MockMvc")
                .containsEntry("usuario_sub", "sub-teste")
                .containsEntry("pessoa_id_perfil", 99L)
                .containsEntry("cadastro_id", java.util.UUID.fromString("6cc70d55-3f39-4e2f-8f11-df45f0e3b911"))
                .containsEntry("registro_dispositivo_id", java.util.UUID.fromString("b4db9c0d-7068-44ff-b54e-bfd0a2db470e"));
    }

    @Test
    void deveValidarComprovanteInternoEConsumirDesafio() throws Exception {
        limparDesafios();
        JsonNode desafio = criarDesafio("IOS");

        mockMvc.perform(post("/identidade/atestacoes/interna/validacoes")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "plataforma": "IOS",
                                  "provedor": "APPLE_APP_ATTEST",
                                  "tipoComprovante": "OBJETO_ATESTACAO",
                                  "identificadorDesafio": "%s",
                                  "desafioBase64": "%s",
                                  "conteudoComprovante": "objeto-atestacao-base64",
                                  "geradoEm": "2026-03-18T21:00:00Z",
                                  "chaveId": "key-id-ios"
                                }
                                """.formatted(
                                desafio.get("identificadorDesafio").asText(),
                                desafio.get("desafioBase64").asText())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusValidacao").value("VALIDADA_LOCALMENTE"))
                .andExpect(jsonPath("$.identificadorDesafio").value(desafio.get("identificadorDesafio").asText()));

        Boolean desafioConsumido = jdbcTemplate.queryForObject("""
                SELECT consumido_em IS NOT NULL
                FROM atestacoes_app_desafios
                WHERE identificador_desafio = ?
                """, Boolean.class, desafio.get("identificadorDesafio").asText());
        assertThat(desafioConsumido).isTrue();
    }

    @Test
    void deveRecusarSegredoInternoInvalido() throws Exception {
        limparDesafios();
        mockMvc.perform(post("/identidade/atestacoes/interna/desafios")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", "segredo-invalido")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "operacao": "LOGIN",
                                  "plataforma": "ANDROID"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    private void limparDesafios() {
        jdbcTemplate.update("DELETE FROM atestacoes_app_desafios");
    }

    private JsonNode criarDesafio(final String plataforma) throws Exception {
        String corpo = mockMvc.perform(post("/identidade/atestacoes/interna/desafios")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "operacao": "LOGIN",
                                  "plataforma": "%s"
                                }
                                """.formatted(plataforma)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(Objects.requireNonNull(corpo));
    }

    private RequestPostProcessor jwtInternoThimisu() {
        return jwt().jwt(jwt -> jwt
                .subject("service-account-thimisu-backend")
                .claim("azp", "thimisu-backend")
                .claim("preferred_username", "service-account-thimisu-backend"));
    }
}
