package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.servico.AutenticacaoSessaoInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.VinculosSociaisInternosServico;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoIntegracaoInterna;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.ConfirmarEmailEAtivarUsuarioInternoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.CriarUsuarioPendenteInternoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.CriarSessaoInternaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.CriarSessaoSocialInternaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao.IdentidadeFederadaInternaApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.RedefinirSenhaInternaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.RenovarSessaoInternaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao.SessaoInternaApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao.UsuarioSessaoInternaApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao.UsuarioPendenteInternoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.VincularIdentidadeFederadaInternaApiRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/identidade/sessoes/interna")
public class SessaoInternaController {

    private static final String HEADER_SEGREDO_INTERNO = "X-Eickrono-Internal-Secret";

    private final AutenticacaoSessaoInternaServico servico;
    private final VinculosSociaisInternosServico vinculosSociaisInternosServico;
    private final ValidadorChamadaInterna validadorChamadaInterna;
    private final String clienteAutenticacao;

    public SessaoInternaController(final AutenticacaoSessaoInternaServico servico,
                                   final VinculosSociaisInternosServico vinculosSociaisInternosServico,
                                   final ConfiguracaoIntegracaoInterna configuracao,
                                   final ValidadorChamadaInterna validadorChamadaInterna) {
        this.servico = Objects.requireNonNull(servico, "servico é obrigatório");
        this.vinculosSociaisInternosServico = Objects.requireNonNull(
                vinculosSociaisInternosServico,
                "vinculosSociaisInternosServico é obrigatório"
        );
        this.clienteAutenticacao = Objects.requireNonNull(
                Objects.requireNonNull(configuracao, "configuracao é obrigatório")
                        .clienteAutenticacao(),
                "integracao.interna.cliente-autenticacao é obrigatório"
        );
        this.validadorChamadaInterna = Objects.requireNonNull(validadorChamadaInterna, "validadorChamadaInterna é obrigatório");
    }

    @PostMapping
    public SessaoInternaApiResposta abrirSessao(@RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
                                                @AuthenticationPrincipal final Jwt jwt,
                                                @Valid @RequestBody final CriarSessaoInternaApiRequest request) {
        validarChamadaInterna(segredoInterno, jwt);
        SessaoInternaAutenticada sessao = servico.autenticar(request.login(), request.senha());
        return SessaoInternaApiResposta.de(sessao);
    }

    @PostMapping("/renovacao")
    public SessaoInternaApiResposta renovarSessao(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @Valid @RequestBody final RenovarSessaoInternaApiRequest request) {
        validarChamadaInterna(segredoInterno, jwt);
        SessaoInternaAutenticada sessao = servico.renovar(request.refreshToken(), request.tokenDispositivo());
        return SessaoInternaApiResposta.de(sessao);
    }

    @PostMapping("/social")
    public SessaoInternaApiResposta abrirSessaoSocial(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @Valid @RequestBody final CriarSessaoSocialInternaApiRequest request) {
        validarChamadaInterna(segredoInterno, jwt);
        SessaoInternaAutenticada sessao = servico.autenticarSocial(request.provedor(), request.tokenExterno());
        return SessaoInternaApiResposta.de(sessao);
    }

    @PostMapping("/usuarios/pendentes")
    public ResponseEntity<UsuarioPendenteInternoApiResposta> criarUsuarioPendente(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @Valid @RequestBody final CriarUsuarioPendenteInternoApiRequest request) {
        validarChamadaInterna(segredoInterno, jwt);
        UsuarioPendenteInternoApiResposta resposta = UsuarioPendenteInternoApiResposta.de(
                servico.criarUsuarioPendente(
                        request.nomeCompleto(),
                        request.usuarioAutenticacao(),
                        request.emailPrincipal(),
                        request.senhaPura()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @PostMapping("/usuarios/{subjectRemoto}/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void redefinirSenha(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @PathVariable final String subjectRemoto,
            @Valid @RequestBody final RedefinirSenhaInternaApiRequest request) {
        validarChamadaInterna(segredoInterno, jwt);
        servico.redefinirSenha(subjectRemoto, request.senha());
    }

    @PostMapping("/usuarios/{subjectRemoto}/ativacao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmarEmailEAtivarUsuario(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @PathVariable final String subjectRemoto,
            @Valid @RequestBody final ConfirmarEmailEAtivarUsuarioInternoApiRequest request) {
        validarChamadaInterna(segredoInterno, jwt);
        servico.confirmarEmailEAtivarUsuario(subjectRemoto, request.nomeCompleto(), request.dataNascimento());
    }

    @DeleteMapping("/usuarios/{subjectRemoto}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerUsuarioPendente(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @PathVariable final String subjectRemoto) {
        validarChamadaInterna(segredoInterno, jwt);
        servico.removerUsuarioPendente(subjectRemoto);
    }

    @PostMapping("/usuarios/{subjectRemoto}/sessoes/encerramento")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void encerrarSessoes(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @PathVariable final String subjectRemoto) {
        validarChamadaInterna(segredoInterno, jwt);
        servico.encerrarSessoes(subjectRemoto);
    }

    @GetMapping("/usuarios")
    public ResponseEntity<UsuarioSessaoInternaApiResposta> buscarUsuarioPorEmail(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @RequestParam final String email) {
        validarChamadaInterna(segredoInterno, jwt);
        return ResponseEntity.of(servico.buscarUsuarioPorEmail(email).map(UsuarioSessaoInternaApiResposta::de));
    }

    @PostMapping("/usuarios/{subjectRemoto}/identidades-federadas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vincularIdentidadeFederada(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @PathVariable final String subjectRemoto,
            @Valid @RequestBody final VincularIdentidadeFederadaInternaApiRequest request) {
        validarChamadaInterna(segredoInterno, jwt);
        vinculosSociaisInternosServico.vincular(
                subjectRemoto,
                resolverProvedor(request.aliasProvedor()),
                request.identificadorExterno(),
                request.nomeUsuarioExterno()
        );
    }

    @GetMapping("/usuarios/{subjectRemoto}/identidades-federadas")
    public List<IdentidadeFederadaInternaApiResposta> listarIdentidadesFederadas(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @PathVariable final String subjectRemoto) {
        validarChamadaInterna(segredoInterno, jwt);
        return vinculosSociaisInternosServico.listar(subjectRemoto).stream()
                .map(MapeadorResultadosRest::paraDto)
                .toList();
    }

    @DeleteMapping("/usuarios/{subjectRemoto}/identidades-federadas/{aliasProvedor}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerIdentidadeFederada(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @PathVariable final String subjectRemoto,
            @PathVariable final String aliasProvedor) {
        validarChamadaInterna(segredoInterno, jwt);
        vinculosSociaisInternosServico.remover(subjectRemoto, resolverProvedor(aliasProvedor));
    }

    private ProvedorVinculoSocial resolverProvedor(final String aliasProvedor) {
        return ProvedorVinculoSocial.fromAlias(aliasProvedor)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provedor social inválido."));
    }

    private void validarChamadaInterna(final String segredoInterno, final Jwt jwt) {
        validadorChamadaInterna.validar(segredoInterno, jwt, "SessaoInternaController", clienteAutenticacao);
    }
}
