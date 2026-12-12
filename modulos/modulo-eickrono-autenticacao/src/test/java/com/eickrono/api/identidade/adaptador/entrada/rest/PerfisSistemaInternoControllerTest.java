package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoIntegracaoInterna;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroContaRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.DisponibilidadeUsuarioSistemaPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.CadastroContaInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigoCadastroEmail;
import com.eickrono.api.identidade.aplicacao.servico.CanalNotificacaoTentativaCadastroEmail;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.servico.ConfirmadorPessoaCadastroServico;
import com.eickrono.api.identidade.aplicacao.servico.ProvisionadorPerfilSistemaServico;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

class PerfisSistemaInternoControllerTest {

    private PerfisSistemaInternoController controller;

    @BeforeEach
    void setUp() {
        ConfiguracaoIntegracaoInterna configuracao = new ConfiguracaoIntegracaoInterna(
                "segredo",
                "eickrono-autenticacao-interno",
                "thimisu-backend",
                "eickrono-keycloak",
                List.of("eickrono-identidade-interno", "thimisu-backend")
        );
        controller = new PerfisSistemaInternoController(
                servicoSemDependenciasUsadas(),
                configuracao,
                new ValidadorChamadaInterna(configuracao)
        );
    }

    @Test
    void rejeitaClienteNaoConfiguradoSemConsultarDisponibilidade() {
        assertThatThrownBy(() -> controller.consultarDisponibilidadePerfilSistema(
                "segredo",
                jwt("cliente-nao-autorizado"),
                "thimisu",
                "usuario"
        ))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception ->
                        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }

    private CadastroContaInternaServico servicoSemDependenciasUsadas() {
        return new CadastroContaInternaServico(
                stub(CadastroContaRepositorioPortaSaida.class),
                stub(ClienteContextoPessoaPerfilSistema.class),
                stub(ClienteAdministracaoCadastroKeycloak.class),
                stub(ProvisionadorPerfilSistemaServico.class),
                stub(ConfirmadorPessoaCadastroServico.class),
                stub(DisponibilidadeUsuarioSistemaPortaSaida.class),
                null,
                stub(CanalEnvioCodigoCadastroEmail.class),
                stub(CanalNotificacaoTentativaCadastroEmail.class),
                stub(ConfiguracaoDispositivo.class),
                Clock.systemUTC(),
                stub(HmacSha256PortaSaida.class),
                null,
                stub(ResolvedorProjetoFluxoPublicoPortaSaida.class)
        );
    }

    private <T> T stub(final Class<T> tipo) {
        return tipo.cast(Proxy.newProxyInstance(
                tipo.getClassLoader(),
                new Class<?>[] {tipo},
                (proxy, metodo, argumentos) -> null
        ));
    }

    private Jwt jwt(final String cliente) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("azp", cliente)
                .build();
    }
}
