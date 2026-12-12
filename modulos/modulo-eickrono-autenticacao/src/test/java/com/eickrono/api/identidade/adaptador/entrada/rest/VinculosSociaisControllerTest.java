package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoSocialResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarVinculosSociaisPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ValidarCredencialSocialNativaPortaEntrada;
import com.eickrono.api.identidade.adaptador.entrada.rest.MapeadorResultadosRest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.AtualizarAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.ConfirmacaoSenhaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.UploadAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.VincularRedeSocialApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculosSociaisDto;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class VinculosSociaisControllerTest {

    @Mock
    private GerenciarVinculosSociaisPortaEntrada vinculoSocialService;

    @Mock
    private ValidarCredencialSocialNativaPortaEntrada validadorCredencialSocialNativaService;

    private VinculosSociaisController controller;

    @BeforeEach
    void setUp() {
        controller = new VinculosSociaisController(vinculoSocialService, validadorCredencialSocialNativaService);
    }

    @Test
    void deveDelegarListagemComAplicacaoId() {
        Jwt jwt = jwt();
        VinculosSociaisResultado respostaEsperada = resultado();
        when(vinculoSocialService.listar(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                "eickrono-thimisu-app")).thenReturn(respostaEsperada);

        ResponseEntity<VinculosSociaisDto> resposta = controller.listar(jwt, "eickrono-thimisu-app");

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(MapeadorResultadosRest.paraDto(respostaEsperada));
        verify(vinculoSocialService).listar(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                "eickrono-thimisu-app");
    }

    @Test
    void deveValidarTokenAntesDeDelegarVinculacao() {
        Jwt jwt = jwt();
        VincularRedeSocialApiRequest request = new VincularRedeSocialApiRequest(
                "google-access-token",
                null,
                "eickrono-thimisu-app",
                "Nome declarado pelo cliente",
                "https://cdn.eickrono.test/avatar-declarado.png",
                "usuario_declarado",
                "Outro nome declarado",
                true
        );
        CredencialSocialValidada credencial = new CredencialSocialValidada(
                "google",
                "google-sub-123",
                "pessoa@google.test",
                "google_user",
                "Pessoa Google",
                "https://cdn.eickrono.test/google.png"
        );
        when(validadorCredencialSocialNativaService.validar(
                eq("google"),
                eq("google-access-token"),
                any(),
                isNull()
        )).thenReturn(credencial);
        VinculosSociaisResultado respostaEsperada = resultado();
        when(vinculoSocialService.vincularValidado(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                "google",
                credencial,
                true,
                "eickrono-thimisu-app"
        )).thenReturn(respostaEsperada);

        ResponseEntity<VinculosSociaisDto> resposta = controller.vincular("google", request, jwt);

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(MapeadorResultadosRest.paraDto(respostaEsperada));
        verify(validadorCredencialSocialNativaService).validar(
                eq("google"),
                eq("google-access-token"),
                any(),
                isNull()
        );
        verify(vinculoSocialService).vincularValidado(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                "google",
                credencial,
                true,
                "eickrono-thimisu-app"
        );
    }

    @Test
    void deveDelegarRemocaoComSenhaConfirmacaoEAplicacaoId() {
        Jwt jwt = jwt();
        ConfirmacaoSenhaApiRequest request = new ConfirmacaoSenhaApiRequest("SenhaAtual123");
        VinculosSociaisResultado respostaEsperada = resultado();
        when(vinculoSocialService.remover(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                "google",
                "SenhaAtual123",
                "eickrono-thimisu-app"
        )).thenReturn(respostaEsperada);

        ResponseEntity<VinculosSociaisDto> resposta = controller.remover(
                "google",
                "eickrono-thimisu-app",
                request,
                jwt
        );

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(MapeadorResultadosRest.paraDto(respostaEsperada));
        verify(vinculoSocialService).remover(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                "google",
                "SenhaAtual123",
                "eickrono-thimisu-app"
        );
    }

    @Test
    void deveDelegarAtualizacaoDoAvatarPreferido() {
        Jwt jwt = jwt();
        AtualizarAvatarPreferidoApiRequest request = new AtualizarAvatarPreferidoApiRequest(
                "eickrono-thimisu-app",
                "SOCIAL",
                "google",
                null
        );
        VinculosSociaisResultado respostaEsperada = resultado();
        when(vinculoSocialService.atualizarAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                MapeadorResultadosRest.paraComando(request))).thenReturn(respostaEsperada);

        ResponseEntity<VinculosSociaisDto> resposta = controller.atualizarAvatarPreferido(request, jwt);

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(MapeadorResultadosRest.paraDto(respostaEsperada));
        verify(vinculoSocialService).atualizarAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                MapeadorResultadosRest.paraComando(request));
    }

    @Test
    void deveDelegarUploadDoAvatarPreferido() {
        Jwt jwt = jwt();
        UploadAvatarPreferidoApiRequest request = new UploadAvatarPreferidoApiRequest(
                "eickrono-thimisu-app",
                "avatar.jpg",
                "image/jpeg",
                3L,
                "YWJj"
        );
        VinculosSociaisResultado respostaEsperada = resultado();
        when(vinculoSocialService.uploadAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                MapeadorResultadosRest.paraComando(request))).thenReturn(respostaEsperada);

        ResponseEntity<VinculosSociaisDto> resposta = controller.uploadAvatarPreferido(request, jwt);

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(MapeadorResultadosRest.paraDto(respostaEsperada));
        verify(vinculoSocialService).uploadAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                MapeadorResultadosRest.paraComando(request));
    }

    private Jwt jwt() {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("sub-123")
                .claim("email", "teste@eickrono.com")
                .claim("name", "Pessoa Teste")
                .build();
    }

    private VinculosSociaisResultado resultado() {
        return new VinculosSociaisResultado(
                List.of(new VinculoSocialResultado(
                        "google",
                        true,
                        true,
                        OffsetDateTime.parse("2026-03-11T18:00:00Z"),
                        "t***@gmail.com",
                        "Pessoa Google",
                        "https://cdn.eickrono.test/google.png",
                        OffsetDateTime.parse("2026-03-11T18:00:00Z"),
                        true,
                        "DISPONIVEL",
                        null
                )),
                "SOCIAL",
                "https://cdn.eickrono.test/google.png"
        );
    }
}
