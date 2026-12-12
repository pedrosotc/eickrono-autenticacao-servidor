package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialProvedorException;
import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialNativaException;
import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialNativaException.Tipo;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoCredenciaisSociaisNativas;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialDeclarada;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;
import com.eickrono.api.identidade.aplicacao.modelo.TokenAppleDecodificado;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ValidarCredencialSocialNativaPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.CredencialSocialNativaPortaSaida;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ValidadorCredencialSocialNativaService implements ValidarCredencialSocialNativaPortaEntrada {

    private final CredencialSocialNativaPortaSaida provedorSocial;
    private final ConfiguracaoCredenciaisSociaisNativas properties;

    public ValidadorCredencialSocialNativaService(final CredencialSocialNativaPortaSaida provedorSocial,
                                                  final ConfiguracaoCredenciaisSociaisNativas properties) {
        this.provedorSocial = Objects.requireNonNull(provedorSocial, "provedorSocial é obrigatório");
        this.properties = Objects.requireNonNull(properties, "properties é obrigatório");
    }

    @Override
    public CredencialSocialValidada validar(final String provedor,
                                            final String tokenExterno,
                                            final CredencialSocialDeclarada declarada) {
        return validar(provedor, tokenExterno, declarada, null);
    }

    @Override
    public CredencialSocialValidada validar(final String provedor,
                                            final String tokenExterno,
                                            final CredencialSocialDeclarada declarada,
                                            final String nonceEsperado) {
        String provedorNormalizado = normalizarProvedor(provedor);
        if (!temTexto(tokenExterno)) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial social ausente.");
        }
        return switch (provedorNormalizado) {
            case "google" -> validarGoogle(tokenExterno, declarada);
            case "apple" -> validarApple(tokenExterno, declarada, nonceEsperado);
            default -> throw falha(Tipo.SOLICITACAO_INVALIDA,
                    "Provedor social não suportado para autenticação nativa.");
        };
    }

    private CredencialSocialValidada validarGoogle(final String accessToken,
                                                   final CredencialSocialDeclarada declarada) {
        Map<String, Object> corpo;
        try {
            corpo = provedorSocial.buscarPerfilGoogle(accessToken).orElse(null);
        } catch (CredencialSocialProvedorException exception) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Google inválida.", exception.getCause());
        }
        if (corpo == null) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Google inválida.");
        }
        String identificadorExterno = texto(corpo.get("sub"));
        if (!temTexto(identificadorExterno)) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Google sem identificador.");
        }
        Object emailInformado = corpo.get("email");
        if (emailInformado != null && !(emailInformado instanceof String)) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Google com e-mail inválido.");
        }
        String email = texto(emailInformado);
        Object emailVerificado = corpo.get("email_verified");
        if (emailVerificado != null && !(emailVerificado instanceof Boolean)) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Google com estado de e-mail inválido.");
        }
        if (temTexto(email) && !Boolean.TRUE.equals(emailVerificado)) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "E-mail Google não verificado.");
        }
        return new CredencialSocialValidada(
                "google",
                identificadorExterno,
                email,
                primeiroTexto(
                        declarada == null ? null : declarada.nomeUsuarioExterno(),
                        texto(corpo.get("preferred_username"))
                ),
                primeiroTexto(texto(corpo.get("name")), declarada == null ? null : declarada.nomeCompleto()),
                primeiroTexto(texto(corpo.get("picture")), declarada == null ? null : declarada.urlAvatarExterno())
        );
    }

    private CredencialSocialValidada validarApple(final String identityToken,
                                                  final CredencialSocialDeclarada declarada,
                                                  final String nonceEsperado) {
        TokenAppleDecodificado token;
        try {
            token = provedorSocial.decodificarTokenApple(identityToken);
        } catch (CredencialSocialProvedorException exception) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Apple inválida.", exception.getCause());
        }
        validarIssuerApple(token);
        validarAudienceApple(token);
        if (!temTexto(token.subject())) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Apple sem identificador.");
        }
        Object nonceRecebido = token.nonce();
        if (!temTexto(nonceEsperado)
                || !(nonceRecebido instanceof String nonce)
                || !nonceEsperado.equals(nonce)) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Apple com nonce inválido.");
        }
        Object emailInformado = token.email();
        if (emailInformado != null && !(emailInformado instanceof String)) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Apple com e-mail inválido.");
        }
        return new CredencialSocialValidada(
                "apple",
                token.subject(),
                texto(emailInformado),
                declarada == null ? null : declarada.nomeUsuarioExterno(),
                declarada == null ? null : declarada.nomeCompleto(),
                declarada == null ? null : declarada.urlAvatarExterno()
        );
    }

    private void validarIssuerApple(final TokenAppleDecodificado token) {
        String issuerEsperado = properties.getApple().getIssuer();
        if (!Objects.equals(issuerEsperado, token.issuer())) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Apple com emissor inválido.");
        }
    }

    private void validarAudienceApple(final TokenAppleDecodificado token) {
        List<String> audienciasPermitidas = properties.getApple().getAudiences();
        if (audienciasPermitidas == null || audienciasPermitidas.isEmpty()) {
            throw falha(Tipo.FALHA_INTERNA, "Audiência Apple não configurada para validação social.");
        }
        boolean audienciaValida = token.audiences().stream()
                .anyMatch(audienciasPermitidas::contains);
        if (!audienciaValida) {
            throw falha(Tipo.CREDENCIAL_INVALIDA, "Credencial Apple com audiência inválida.");
        }
    }

    private static String normalizarProvedor(final String provedor) {
        if (!temTexto(provedor)) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "Provedor social é obrigatório.");
        }
        return provedor.trim().toLowerCase(Locale.ROOT);
    }

    private static String texto(final Object valor) {
        return valor instanceof String texto && temTexto(texto) ? texto.trim() : null;
    }

    private static String primeiroTexto(final String... valores) {
        for (String valor : valores) {
            if (temTexto(valor)) {
                return valor.trim();
            }
        }
        return null;
    }

    private static boolean temTexto(final String valor) {
        return valor != null && !valor.isBlank();
    }

    private static CredencialSocialNativaException falha(final Tipo tipo, final String mensagem) {
        return new CredencialSocialNativaException(tipo, mensagem);
    }

    private static CredencialSocialNativaException falha(final Tipo tipo,
                                                          final String mensagem,
                                                          final Throwable causa) {
        return new CredencialSocialNativaException(tipo, mensagem, causa);
    }
}
