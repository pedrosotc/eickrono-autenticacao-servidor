package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarVinculosSociaisPortaEntrada;
import com.eickrono.api.identidade.adaptador.entrada.rest.MapeadorResultadosRest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.AtualizarAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.UploadAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculosSociaisDto;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class AvatarPreferidoControllerTest {

    @Mock
    private GerenciarVinculosSociaisPortaEntrada vinculoSocialService;

    private AvatarPreferidoController controller;

    @BeforeEach
    void setUp() {
        controller = new AvatarPreferidoController(vinculoSocialService);
    }

    @Test
    void deveDelegarAtualizacaoDoAvatarPreferidoPelaRotaCanonicaDaConta() {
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

        ResponseEntity<VinculosSociaisDto> resposta = controller.atualizar(request, jwt);

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(MapeadorResultadosRest.paraDto(respostaEsperada));
        verify(vinculoSocialService).atualizarAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                MapeadorResultadosRest.paraComando(request));
    }

    @Test
    void deveDelegarUploadDoAvatarPreferidoPelaRotaCanonicaDaConta() {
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

        ResponseEntity<VinculosSociaisDto> resposta = controller.upload(request, jwt);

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
                List.of(),
                "URL_EXTERNA",
                "https://cdn.eickrono.test/avatar.jpg"
        );
    }
}
