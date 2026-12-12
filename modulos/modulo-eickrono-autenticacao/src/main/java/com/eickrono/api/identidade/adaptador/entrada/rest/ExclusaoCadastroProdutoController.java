package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ExecutarExclusaoCadastroProdutoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.SimularExclusaoCadastroProdutoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.admin.ExclusaoCadastroProdutoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin.ExclusaoCadastroProdutoApiResposta;
import jakarta.validation.Valid;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interna/usuarios/exclusoes")
public class ExclusaoCadastroProdutoController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExclusaoCadastroProdutoController.class);

    private final SimularExclusaoCadastroProdutoPortaEntrada dryRunService;
    private final ExecutarExclusaoCadastroProdutoPortaEntrada execucaoService;

    public ExclusaoCadastroProdutoController(final SimularExclusaoCadastroProdutoPortaEntrada dryRunService,
                                             final ExecutarExclusaoCadastroProdutoPortaEntrada execucaoService) {
        this.dryRunService = Objects.requireNonNull(dryRunService, "dryRunService e obrigatorio");
        this.execucaoService = Objects.requireNonNull(execucaoService, "execucaoService e obrigatorio");
    }

    @PostMapping
    public ResponseEntity<ExclusaoCadastroProdutoApiResposta> excluirCadastroProduto(
            @Valid @RequestBody final ExclusaoCadastroProdutoApiRequest requisicao) {
        LOGGER.info(
                "exclusao_cadastro_produto_requisicao_recebida dryRun={} usuarioPublicoProdutoInformado={} perfilProdutoIdPresente={}",
                requisicao.dryRun(),
                requisicao.usuarioPublicoProduto() != null && !requisicao.usuarioPublicoProduto().isBlank(),
                requisicao.perfilProdutoId() != null && !requisicao.perfilProdutoId().isBlank()
        );
        var comando = MapeadorResultadosRest.paraComando(requisicao);
        if (!requisicao.dryRun()) {
            ExclusaoCadastroProdutoResultado resultado;
            try {
                resultado = execucaoService.executar(comando);
            } catch (ExclusaoCadastroProdutoException exception) {
                throw paraResponseStatus(exception);
            }
            ExclusaoCadastroProdutoApiResposta resposta = MapeadorResultadosRest.paraDto(resultado);
            LOGGER.info(
                    "exclusao_cadastro_produto_requisicao_concluida dryRun=false correlacaoId={} bloqueios={} acoes={} preservados={}",
                    resposta.correlacaoId(),
                    resposta.bloqueios().size(),
                    resposta.acoes().size(),
                    resposta.preservados().size()
            );
            return ResponseEntity.ok(resposta);
        }
        ExclusaoCadastroProdutoResultado resultado;
        try {
            resultado = dryRunService.simular(comando);
        } catch (ExclusaoCadastroProdutoException exception) {
            throw paraResponseStatus(exception);
        }
        ExclusaoCadastroProdutoApiResposta resposta = MapeadorResultadosRest.paraDto(resultado);
        LOGGER.info(
                "exclusao_cadastro_produto_requisicao_concluida dryRun=true correlacaoId={} bloqueios={} acoes={} preservados={}",
                resposta.correlacaoId(),
                resposta.bloqueios().size(),
                resposta.acoes().size(),
                resposta.preservados().size()
        );
        return ResponseEntity.ok(resposta);
    }

    private ResponseStatusException paraResponseStatus(final ExclusaoCadastroProdutoException exception) {
        return new ResponseStatusException(
                MapeadorStatusExclusaoCadastroProduto.paraStatus(exception),
                exception.getMessage(),
                exception.getCause()
        );
    }
}
