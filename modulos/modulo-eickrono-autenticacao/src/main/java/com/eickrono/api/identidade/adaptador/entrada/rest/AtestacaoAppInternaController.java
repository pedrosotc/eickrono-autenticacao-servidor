package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoAtestacaoAppConcluida;
import com.eickrono.api.identidade.aplicacao.porta.entrada.AtestarAplicativoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoIntegracaoInterna;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.atestacao.CriarDesafioAtestacaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.atestacao.DesafioAtestacaoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.atestacao.ValidacaoAtestacaoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.atestacao.ValidarAtestacaoApiRequest;
import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/identidade/atestacoes/interna")
public class AtestacaoAppInternaController {

    private static final String HEADER_SEGREDO_INTERNO = "X-Eickrono-Internal-Secret";
    private static final String HEADER_CLIENT_IP = "X-Eickrono-Client-Ip";
    private static final String HEADER_CLIENT_USER_AGENT = "X-Eickrono-Client-User-Agent";

    private final AtestarAplicativoPortaEntrada servico;
    private final ValidadorChamadaInterna validadorChamadaInterna;
    private final String clienteThimisu;

    public AtestacaoAppInternaController(final AtestarAplicativoPortaEntrada servico,
                                         final ConfiguracaoIntegracaoInterna configuracao,
                                         final ValidadorChamadaInterna validadorChamadaInterna) {
        this.servico = Objects.requireNonNull(servico, "servico é obrigatório");
        this.clienteThimisu = Objects.requireNonNull(
                Objects.requireNonNull(configuracao, "configuracao é obrigatório")
                        .clienteThimisu(),
                "integracao.interna.cliente-thimisu é obrigatório"
        );
        this.validadorChamadaInterna = Objects.requireNonNull(validadorChamadaInterna, "validadorChamadaInterna é obrigatório");
    }

    @PostMapping("/desafios")
    @ResponseStatus(HttpStatus.CREATED)
    public DesafioAtestacaoApiResposta criarDesafio(@RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
                                                    @AuthenticationPrincipal final Jwt jwt,
                                                    @RequestHeader(value = HEADER_CLIENT_IP, required = false) final String ipOriginal,
                                                    @RequestHeader(value = HEADER_CLIENT_USER_AGENT, required = false) final String userAgentOriginal,
                                                    @Valid @RequestBody final CriarDesafioAtestacaoApiRequest request) {
        validadorChamadaInterna.validar(segredoInterno, jwt, "AtestacaoAppInternaController", clienteThimisu);
        DesafioAtestacaoGerado desafio = servico.gerarDesafio(
                request.operacao(),
                request.plataforma(),
                request.usuarioSub(),
                request.pessoaIdPerfil(),
                request.cadastroId(),
                request.registroDispositivoId(),
                ipOriginal,
                userAgentOriginal
        );
        return MapeadorResultadosRest.paraDto(desafio);
    }

    @PostMapping("/validacoes")
    public ValidacaoAtestacaoApiResposta validarAtestacao(@RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
                                                          @AuthenticationPrincipal final Jwt jwt,
                                                          @Valid @RequestBody final ValidarAtestacaoApiRequest request) {
        validadorChamadaInterna.validar(segredoInterno, jwt, "AtestacaoAppInternaController", clienteThimisu);
        ValidacaoAtestacaoAppConcluida validacao = servico.validarComprovante(request.paraEntradaAplicacao());
        return MapeadorResultadosRest.paraDto(validacao);
    }
}
