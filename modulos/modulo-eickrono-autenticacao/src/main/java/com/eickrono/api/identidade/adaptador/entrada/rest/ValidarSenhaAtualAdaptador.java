package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.porta.entrada.AutenticarSessaoInternaPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ValidarSenhaAtualPortaSaida;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Adapta erros do provedor de sessão ao resultado de validação de senha. */
@Component
public class ValidarSenhaAtualAdaptador implements ValidarSenhaAtualPortaSaida {

    private final AutenticarSessaoInternaPortaEntrada autenticacaoSessaoInterna;

    public ValidarSenhaAtualAdaptador(final AutenticarSessaoInternaPortaEntrada autenticacaoSessaoInterna) {
        this.autenticacaoSessaoInterna = Objects.requireNonNull(
                autenticacaoSessaoInterna,
                "autenticacaoSessaoInterna é obrigatória");
    }

    @Override
    public boolean validar(final String email, final String senha) {
        try {
            autenticacaoSessaoInterna.autenticar(email, senha);
            return true;
        } catch (ResponseStatusException excecao) {
            if (excecao.getStatusCode().value() == HttpStatus.UNAUTHORIZED.value()) {
                return false;
            }
            throw excecao;
        }
    }
}
