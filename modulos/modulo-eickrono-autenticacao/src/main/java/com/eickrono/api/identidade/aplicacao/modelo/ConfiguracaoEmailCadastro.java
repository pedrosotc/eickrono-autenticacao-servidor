package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.Objects;

/**
 * Representa os dados de remetente e conteúdo usados por notificações de cadastro.
 *
 * @param fornecedor identificador do canal de e-mail selecionado.
 * @param remetente endereço remetente das mensagens.
 * @param responderPara endereço opcional de resposta.
 * @param assunto assunto da confirmação de cadastro.
 * @param assuntoRecuperacaoSenha assunto da recuperação de senha.
 * @param assuntoTentativaCadastroEmailExistente assunto da tentativa em e-mail existente.
 * @param nomeAplicacao nome exibido no corpo das mensagens.
 */
public record ConfiguracaoEmailCadastro(
        String fornecedor,
        String remetente,
        String responderPara,
        String assunto,
        String assuntoRecuperacaoSenha,
        String assuntoTentativaCadastroEmailExistente,
        String nomeAplicacao) {

    /**
     * Valida os campos mínimos usados na criação das mensagens.
     *
     * @param fornecedor canal selecionado.
     * @param remetente e-mail remetente.
     * @param responderPara e-mail de resposta opcional.
     * @param assunto assunto de cadastro.
     * @param assuntoRecuperacaoSenha assunto de recuperação.
     * @param assuntoTentativaCadastroEmailExistente assunto de alerta.
     * @param nomeAplicacao nome exibido.
     */
    public ConfiguracaoEmailCadastro {
        fornecedor = Objects.requireNonNull(fornecedor, "fornecedor é obrigatório");
        remetente = Objects.requireNonNull(remetente, "remetente é obrigatório");
        assunto = Objects.requireNonNull(assunto, "assunto é obrigatório");
        assuntoRecuperacaoSenha = Objects.requireNonNull(
                assuntoRecuperacaoSenha, "assuntoRecuperacaoSenha é obrigatório");
        assuntoTentativaCadastroEmailExistente = Objects.requireNonNull(
                assuntoTentativaCadastroEmailExistente,
                "assuntoTentativaCadastroEmailExistente é obrigatório");
        nomeAplicacao = Objects.requireNonNull(nomeAplicacao, "nomeAplicacao é obrigatório");
    }
}
