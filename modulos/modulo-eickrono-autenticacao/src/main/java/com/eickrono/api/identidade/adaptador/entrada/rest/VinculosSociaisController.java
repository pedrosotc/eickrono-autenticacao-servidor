package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.comando.AtualizarAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.comando.UploadAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialDeclarada;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarVinculosSociaisPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ValidarCredencialSocialNativaPortaEntrada;
import com.eickrono.api.identidade.adaptador.entrada.rest.MapeadorResultadosRest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.AtualizarAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.VincularRedeSocialApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.ConfirmacaoSenhaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.UploadAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculosSociaisDto;
import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints para gerenciar vínculos sociais.
 */
@RestController
@RequestMapping({"/identidade/vinculos-sociais", "/api/conta/redes-sociais"})
public class VinculosSociaisController {

    private final GerenciarVinculosSociaisPortaEntrada vinculoSocialService;
    private final ValidarCredencialSocialNativaPortaEntrada validadorCredencialSocialNativaService;

    public VinculosSociaisController(final GerenciarVinculosSociaisPortaEntrada vinculoSocialService,
                                     final ValidarCredencialSocialNativaPortaEntrada validadorCredencialSocialNativaService) {
        this.vinculoSocialService = Objects.requireNonNull(vinculoSocialService, "vinculoSocialService é obrigatório");
        this.validadorCredencialSocialNativaService = Objects.requireNonNull(
                validadorCredencialSocialNativaService,
                "validadorCredencialSocialNativaService é obrigatório");
    }

    @GetMapping
    public ResponseEntity<VinculosSociaisDto> listar(@AuthenticationPrincipal final Jwt jwt,
                                                     @RequestParam(value = "aplicacaoId", required = false)
                                                     final String aplicacaoId) {
        VinculosSociaisResultado resultado = vinculoSocialService.listar(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                aplicacaoId);
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }

    @PostMapping("/{provedor}")
    public ResponseEntity<VinculosSociaisDto> vincular(@PathVariable("provedor") final String provedor,
                                                       @Valid @RequestBody final VincularRedeSocialApiRequest requisicao,
                                                       @AuthenticationPrincipal final Jwt jwt) {
        VincularRedeSocialApiRequest requisicaoLocal = Objects.requireNonNull(requisicao, "requisicao é obrigatória");
        CredencialSocialValidada credencial = validadorCredencialSocialNativaService.validar(
                provedor,
                requisicaoLocal.tokenExterno(),
                new CredencialSocialDeclarada(
                        requisicaoLocal.nomeUsuarioExterno(),
                        primeiroTexto(requisicaoLocal.nomeCompleto(), requisicaoLocal.nomeExibicaoExterno()),
                        requisicaoLocal.urlAvatarExterno()),
                requisicaoLocal.nonceEsperado());
        VinculosSociaisResultado resultado = vinculoSocialService.vincularValidado(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                provedor,
                credencial,
                Boolean.TRUE.equals(requisicaoLocal.avatarPreferido()),
                requisicaoLocal.aplicacaoId());
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }

    @PostMapping("/{provedor}/sincronizacao")
    public ResponseEntity<VinculosSociaisDto> sincronizar(@PathVariable("provedor") final String provedor,
                                                          @RequestParam(value = "aplicacaoId", required = false)
                                                          final String aplicacaoId,
                                                          @AuthenticationPrincipal final Jwt jwt) {
        VinculosSociaisResultado resultado = vinculoSocialService.sincronizar(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                provedor,
                aplicacaoId);
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }

    @DeleteMapping("/{provedor}")
    public ResponseEntity<VinculosSociaisDto> remover(@PathVariable("provedor") final String provedor,
                                                      @RequestParam(value = "aplicacaoId", required = false)
                                                      final String aplicacaoId,
                                                      @RequestBody(required = false) final ConfirmacaoSenhaApiRequest requisicao,
                                                      @AuthenticationPrincipal final Jwt jwt) {
        VinculosSociaisResultado resultado = vinculoSocialService.remover(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                provedor,
                requisicao == null ? null : requisicao.senhaObrigatoria(),
                aplicacaoId);
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }

    @PutMapping("/avatar-preferido")
    public ResponseEntity<VinculosSociaisDto> atualizarAvatarPreferido(
            @Valid @RequestBody final AtualizarAvatarPreferidoApiRequest requisicao,
            @AuthenticationPrincipal final Jwt jwt) {
        AtualizarAvatarPreferidoComando comando = MapeadorResultadosRest.paraComando(
                Objects.requireNonNull(requisicao, "requisicao é obrigatória"));
        VinculosSociaisResultado resultado = vinculoSocialService.atualizarAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                comando);
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }

    @PutMapping("/avatar-preferido/upload")
    public ResponseEntity<VinculosSociaisDto> uploadAvatarPreferido(
            @Valid @RequestBody final UploadAvatarPreferidoApiRequest requisicao,
            @AuthenticationPrincipal final Jwt jwt) {
        UploadAvatarPreferidoComando comando = MapeadorResultadosRest.paraComando(
                Objects.requireNonNull(requisicao, "requisicao é obrigatória"));
        VinculosSociaisResultado resultado = vinculoSocialService.uploadAvatarPreferido(
                MapeadorResultadosRest.paraIdentidadeAutenticada(jwt),
                comando);
        return ResponseEntity.ok(MapeadorResultadosRest.paraDto(resultado));
    }

    private static boolean temTexto(final String valor) {
        return valor != null && !valor.isBlank();
    }

    private static String primeiroTexto(final String primeiro, final String segundo) {
        if (temTexto(primeiro)) {
            return primeiro.trim();
        }
        if (temTexto(segundo)) {
            return segundo.trim();
        }
        return null;
    }
}
