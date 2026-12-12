package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.comando.AtualizarAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.comando.UploadAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarVinculosSociaisPortaEntrada;
import com.eickrono.api.identidade.adaptador.entrada.rest.MapeadorResultadosRest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.AtualizarAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.UploadAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculosSociaisDto;
import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints canônicos da conta autenticada para definir a foto principal.
 */
@RestController
@RequestMapping("/api/conta/avatar-preferido")
public class AvatarPreferidoController {

    private final GerenciarVinculosSociaisPortaEntrada vinculoSocialService;

    public AvatarPreferidoController(final GerenciarVinculosSociaisPortaEntrada vinculoSocialService) {
        this.vinculoSocialService = Objects.requireNonNull(vinculoSocialService, "vinculoSocialService é obrigatório");
    }

    @PutMapping
    public ResponseEntity<VinculosSociaisDto> atualizar(
            @Valid @RequestBody final AtualizarAvatarPreferidoApiRequest requisicao,
            @AuthenticationPrincipal final Jwt jwt) {
        AtualizarAvatarPreferidoComando comando = MapeadorResultadosRest.paraComando(
                Objects.requireNonNull(requisicao, "requisicao é obrigatória"));
        VinculosSociaisResultado resultado = vinculoSocialService.atualizarAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                comando);
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }

    @PutMapping("/upload")
    public ResponseEntity<VinculosSociaisDto> upload(
            @Valid @RequestBody final UploadAvatarPreferidoApiRequest requisicao,
            @AuthenticationPrincipal final Jwt jwt) {
        UploadAvatarPreferidoComando comando = MapeadorResultadosRest.paraComando(
                Objects.requireNonNull(requisicao, "requisicao é obrigatória"));
        VinculosSociaisResultado resultado = vinculoSocialService.uploadAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                comando);
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }
}
