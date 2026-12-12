package com.eickrono.api.identidade.adaptador.entrada.rest.request;

public record ConfirmacaoSenhaApiRequest(
        String senhaConfirmacao
) {

    public String senhaObrigatoria() {
        return senhaConfirmacao == null ? "" : senhaConfirmacao;
    }
}
