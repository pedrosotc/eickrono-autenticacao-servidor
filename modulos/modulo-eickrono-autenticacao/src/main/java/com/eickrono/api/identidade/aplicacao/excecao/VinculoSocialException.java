package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Map;
import java.util.Objects;

/** Falha de negócio de vínculo social, sem dependência do protocolo HTTP. */
public final class VinculoSocialException extends RuntimeException {

    public enum Tipo {
        SOLICITACAO_INVALIDA,
        CONFLITO,
        CREDENCIAL_INVALIDA,
        SERVICO_EXTERNO_INDISPONIVEL
    }

    private static final String CODIGO_GENERICO = "api_autenticada_erro";

    private final Tipo tipo;
    private final String codigo;
    private final Map<String, Object> detalhes;

    private VinculoSocialException(final Tipo tipo,
                                   final String codigo,
                                   final String mensagem,
                                   final Map<String, Object> detalhes) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"));
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
        this.codigo = Objects.requireNonNull(codigo, "codigo é obrigatório");
        this.detalhes = detalhes == null || detalhes.isEmpty() ? null : Map.copyOf(detalhes);
    }

    public Tipo tipo() {
        return tipo;
    }

    public String codigo() {
        return codigo;
    }

    public Map<String, Object> detalhes() {
        return detalhes;
    }

    public static VinculoSocialException solicitacaoInvalida(final String mensagem) {
        return new VinculoSocialException(Tipo.SOLICITACAO_INVALIDA, CODIGO_GENERICO, mensagem, null);
    }

    public static VinculoSocialException conflito(final String mensagem) {
        return new VinculoSocialException(Tipo.CONFLITO, CODIGO_GENERICO, mensagem, null);
    }

    public static VinculoSocialException servicoExternoIndisponivel(final String mensagem) {
        return new VinculoSocialException(Tipo.SERVICO_EXTERNO_INDISPONIVEL, CODIGO_GENERICO, mensagem, null);
    }

    public static VinculoSocialException senhaConfirmacaoObrigatoria(final String provedor) {
        return new VinculoSocialException(
                Tipo.SOLICITACAO_INVALIDA,
                "senha_confirmacao_obrigatoria",
                "Informe a senha atual para confirmar a desvinculação.",
                detalhesReautenticacao(provedor));
    }

    public static VinculoSocialException reautenticacaoIndisponivel(final String provedor) {
        return new VinculoSocialException(
                Tipo.CONFLITO,
                "reautenticacao_senha_indisponivel",
                "Esta conta não possui autenticação por senha disponível para confirmar a operação.",
                detalhesReautenticacao(provedor));
    }

    public static VinculoSocialException senhaConfirmacaoInvalida(final String provedor) {
        return new VinculoSocialException(
                Tipo.CREDENCIAL_INVALIDA,
                "senha_confirmacao_invalida",
                "A senha informada não confere com a conta atual.",
                detalhesReautenticacao(provedor));
    }

    private static Map<String, Object> detalhesReautenticacao(final String provedor) {
        return Map.of("provedor", provedor, "exigeReautenticacao", true);
    }
}
