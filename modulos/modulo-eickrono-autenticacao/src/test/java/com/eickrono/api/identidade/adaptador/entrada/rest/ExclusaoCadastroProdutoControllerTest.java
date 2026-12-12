package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ExecutarExclusaoCadastroProdutoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.SimularExclusaoCadastroProdutoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.resultado.AlvosExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.admin.ExclusaoCadastroProdutoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin.ExclusaoCadastroProdutoApiResposta;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ExclusaoCadastroProdutoControllerTest {

    @Mock
    private SimularExclusaoCadastroProdutoPortaEntrada dryRunService;

    @Mock
    private ExecutarExclusaoCadastroProdutoPortaEntrada execucaoService;

    private ExclusaoCadastroProdutoController controller;

    @BeforeEach
    void setUp() {
        controller = new ExclusaoCadastroProdutoController(dryRunService, execucaoService);
    }

    @Test
    void deveDelegarDryRunParaServico() {
        ExclusaoCadastroProdutoApiRequest request = new ExclusaoCadastroProdutoApiRequest(
                "THIMISU",
                "pedrosotc",
                null,
                true,
                "QA",
                null
        );
        ExclusaoCadastroProdutoResultado resultadoEsperado = new ExclusaoCadastroProdutoResultado(
                "correlacao",
                true,
                new AlvosExclusaoCadastroProdutoResultado(
                        "THIMISU",
                        "pedrosotc",
                        null,
                        List.of(),
                        List.of()
                ),
                List.of(),
                List.of(),
                List.of()
        );
        ExclusaoCadastroProdutoComando comando = MapeadorResultadosRest.paraComando(request);
        ExclusaoCadastroProdutoApiResposta respostaEsperada = MapeadorResultadosRest.paraDto(resultadoEsperado);
        when(dryRunService.simular(comando)).thenReturn(resultadoEsperado);

        var resposta = controller.excluirCadastroProduto(request);

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(respostaEsperada);
        verify(dryRunService).simular(comando);
    }

    @Test
    void devePreservarStatusHttpDaFalhaDeValidacaoDoDryRun() {
        ExclusaoCadastroProdutoApiRequest request = new ExclusaoCadastroProdutoApiRequest(
                "THIMISU",
                null,
                null,
                true,
                "QA",
                null
        );
        ExclusaoCadastroProdutoComando comando = MapeadorResultadosRest.paraComando(request);
        when(dryRunService.simular(comando)).thenThrow(new ExclusaoCadastroProdutoException(
                ExclusaoCadastroProdutoException.Tipo.SOLICITACAO_INVALIDA,
                "usuarioPublicoProduto ou perfilProdutoId deve ser informado."
        ));

        assertThatThrownBy(() -> controller.excluirCadastroProduto(request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void deveDelegarExecucaoParaServicoQuandoDryRunForFalso() {
        ExclusaoCadastroProdutoApiRequest request = new ExclusaoCadastroProdutoApiRequest(
                "THIMISU",
                "pedrosotc",
                null,
                false,
                "QA",
                "00000000-0000-0000-0000-000000000001"
        );
        ExclusaoCadastroProdutoResultado resultadoEsperado = new ExclusaoCadastroProdutoResultado(
                "correlacao",
                false,
                new AlvosExclusaoCadastroProdutoResultado(
                        "THIMISU",
                        "pedrosotc",
                        null,
                        List.of(),
                        List.of()
                ),
                List.of(),
                List.of(),
                List.of()
        );
        ExclusaoCadastroProdutoComando comando = MapeadorResultadosRest.paraComando(request);
        ExclusaoCadastroProdutoApiResposta respostaEsperada = MapeadorResultadosRest.paraDto(resultadoEsperado);
        when(execucaoService.executar(comando)).thenReturn(resultadoEsperado);

        var resposta = controller.excluirCadastroProduto(request);

        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getBody()).isEqualTo(respostaEsperada);
        verify(execucaoService).executar(comando);
    }

    @Test
    void devePreservarStatusHttpDaFalhaDeExecucao() {
        ExclusaoCadastroProdutoApiRequest request = new ExclusaoCadastroProdutoApiRequest(
                "THIMISU",
                "pedrosotc",
                null,
                false,
                "QA",
                "00000000-0000-0000-0000-000000000001"
        );
        ExclusaoCadastroProdutoComando comando = MapeadorResultadosRest.paraComando(request);
        when(execucaoService.executar(comando)).thenThrow(new ExclusaoCadastroProdutoException(
                ExclusaoCadastroProdutoException.Tipo.PLANO_DIVERGENTE,
                "O plano atual diverge do dryRun aprovado; execute novo dryRun."
        ));

        assertThatThrownBy(() -> controller.excluirCadastroProduto(request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deveMapearCadaTipoDeFalhaParaSeuStatusHttp() {
        assertThat(MapeadorStatusExclusaoCadastroProduto.paraStatus(new ExclusaoCadastroProdutoException(
                ExclusaoCadastroProdutoException.Tipo.SOLICITACAO_INVALIDA,
                "solicitação inválida"
        ))).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(MapeadorStatusExclusaoCadastroProduto.paraStatus(new ExclusaoCadastroProdutoException(
                ExclusaoCadastroProdutoException.Tipo.PLANO_INVALIDO,
                "plano inválido"
        ))).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(MapeadorStatusExclusaoCadastroProduto.paraStatus(new ExclusaoCadastroProdutoException(
                ExclusaoCadastroProdutoException.Tipo.PLANO_DIVERGENTE,
                "plano divergente"
        ))).isEqualTo(HttpStatus.CONFLICT);
    }
}
