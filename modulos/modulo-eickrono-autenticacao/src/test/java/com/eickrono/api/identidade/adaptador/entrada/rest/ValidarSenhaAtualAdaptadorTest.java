package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.AutenticarSessaoInternaPortaEntrada;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ValidarSenhaAtualAdaptadorTest {

    @Mock
    private AutenticarSessaoInternaPortaEntrada autenticacaoSessaoInterna;

    private ValidarSenhaAtualAdaptador adaptador;

    @BeforeEach
    void setUp() {
        adaptador = new ValidarSenhaAtualAdaptador(autenticacaoSessaoInterna);
    }

    @Test
    void deveConsiderarValidaSenhaAceitaPeloProvedor() {
        when(autenticacaoSessaoInterna.autenticar("pessoa@eickrono.com", "senha"))
                .thenReturn(new SessaoInternaAutenticada(true, "Bearer", "access", "refresh", 300L));

        assertThat(adaptador.validar("pessoa@eickrono.com", "senha")).isTrue();
    }

    @Test
    void deveRetornarFalsoQuandoProvedorRejeitarCredencial() {
        when(autenticacaoSessaoInterna.autenticar("pessoa@eickrono.com", "senha"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "credenciais_invalidas"));

        assertThat(adaptador.validar("pessoa@eickrono.com", "senha")).isFalse();
        verify(autenticacaoSessaoInterna).autenticar("pessoa@eickrono.com", "senha");
    }

    @Test
    void devePropagarFalhasNaoRelacionadasAValidacaoDaSenha() {
        when(autenticacaoSessaoInterna.autenticar("pessoa@eickrono.com", "senha"))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "provedor indisponível"));

        assertThatThrownBy(() -> adaptador.validar("pessoa@eickrono.com", "senha"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("provedor indisponível");
    }
}
