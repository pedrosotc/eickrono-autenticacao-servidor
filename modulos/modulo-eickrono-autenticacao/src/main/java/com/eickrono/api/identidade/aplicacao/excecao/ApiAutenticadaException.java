package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Map;
import java.util.Objects;

public class ApiAutenticadaException extends RuntimeException {

    private static final int STATUS_CONFLITO = 409;

    private final int statusCode;
    private final String codigo;
    private final Map<String, Object> detalhes;

    public ApiAutenticadaException(final int statusCode,
                                   final String codigo,
                                   final String mensagem) {
        this(statusCode, codigo, mensagem, null);
    }

    public ApiAutenticadaException(final int statusCode,
                                   final String codigo,
                                   final String mensagem,
                                   final Map<String, Object> detalhes) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"));
        this.statusCode = statusCode;
        this.codigo = Objects.requireNonNull(codigo, "codigo é obrigatório");
        this.detalhes = detalhes == null || detalhes.isEmpty() ? null : Map.copyOf(detalhes);
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getCodigo() {
        return codigo;
    }

    public Map<String, Object> getDetalhes() {
        return detalhes;
    }

    public static ApiAutenticadaException conflito(final String codigo,
                                                   final String mensagem,
                                                   final Map<String, Object> detalhes) {
        return new ApiAutenticadaException(STATUS_CONFLITO, codigo, mensagem, detalhes);
    }
}
