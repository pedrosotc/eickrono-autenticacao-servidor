package com.eickrono.api.identidade.adaptador.saida.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.excecao.FluxoPublicoException;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ResolvedorProjetoFluxoPublicoJdbcAdaptadorTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Captor
    private ArgumentCaptor<MapSqlParameterSource> parametros;

    private ResolvedorProjetoFluxoPublicoJdbcAdaptador adaptador;

    @BeforeEach
    void configurar() {
        adaptador = new ResolvedorProjetoFluxoPublicoJdbcAdaptador(jdbcTemplate);
    }

    @Test
    void deveNormalizarCodigoEDevolverProjetoAtivo() {
        ProjetoFluxoPublicoResolvido esperado = new ProjetoFluxoPublicoResolvido(
                42L, "thimisu", "Thimisu", "APP", "Thimisu", "EMAIL", true);
        when(jdbcTemplate.query(anyString(), any(MapSqlParameterSource.class),
                ArgumentMatchers.<RowMapper<ProjetoFluxoPublicoResolvido>>any()))
                .thenReturn(List.of(esperado));

        ProjetoFluxoPublicoResolvido resultado = adaptador.resolverAtivo("  THIMISU ");

        assertThat(resultado).isSameAs(esperado);
        verify(jdbcTemplate).query(anyString(), parametros.capture(),
                ArgumentMatchers.<RowMapper<ProjetoFluxoPublicoResolvido>>any());
        assertThat(parametros.getValue().getValue("codigo")).isEqualTo("thimisu");
    }

    @Test
    void deveRejeitarCodigoEmBrancoSemConsultarBanco() {
        assertThatThrownBy(() -> adaptador.resolverAtivo("  "))
                .isInstanceOf(FluxoPublicoException.class)
                .satisfies(erro -> {
                    FluxoPublicoException fluxo = (FluxoPublicoException) erro;
                    assertThat(fluxo.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
                    assertThat(fluxo.getCodigo()).isEqualTo("aplicacao_nao_habilitada");
                });

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void deveRejeitarProjetoInativoOuInexistente() {
        when(jdbcTemplate.query(anyString(), any(MapSqlParameterSource.class),
                ArgumentMatchers.<RowMapper<ProjetoFluxoPublicoResolvido>>any()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> adaptador.resolverAtivo("inexistente"))
                .isInstanceOf(FluxoPublicoException.class)
                .satisfies(erro -> {
                    FluxoPublicoException fluxo = (FluxoPublicoException) erro;
                    assertThat(fluxo.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
                    assertThat(fluxo.getCodigo()).isEqualTo("aplicacao_nao_habilitada");
                });
    }
}
