package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.excecao.SegurancaAplicativoReprovadaException;
import com.eickrono.api.identidade.aplicacao.comando.AvaliacaoSegurancaAplicativoComando;
import com.eickrono.api.identidade.aplicacao.modelo.AvaliacaoSegurancaAplicativoRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSegurancaAplicativo;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class AvaliacaoSegurancaAplicativoService {

    private static final int PONTOS_ROOT_OU_JAILBREAK = 50;
    private static final int PONTOS_DEBUGGER = 25;
    private static final int PONTOS_HOOKING = 40;
    private static final int PONTOS_TAMPER = 35;
    private static final int PONTOS_CAPTURA_TELA = 10;
    private static final int PONTOS_ASSINATURA_INVALIDA = 35;
    private static final int PONTOS_IDENTIDADE_APLICATIVO_INVALIDA = 35;
    private static final int PONTOS_PLATAFORMA_DIVERGENTE = 45;
    private static final int PONTOS_APLICACAO_NAO_PERMITIDA = 70;
    private static final int SCORE_RISCO_MAXIMO = 100;
    private static final int PONTOS_ATRIBUTO_ATESTACAO_DIVERGENTE = 40;
    private static final int PONTOS_PROVEDOR_ATESTACAO_DIVERGENTE = 30;

    private final ConfiguracaoSegurancaAplicativo properties;
    private final ConfiguracaoAtestacaoApp atestacaoAppProperties;
    private final AuditoriaService auditoriaService;

    public AvaliacaoSegurancaAplicativoService(final ConfiguracaoSegurancaAplicativo properties,
                                               final ConfiguracaoAtestacaoApp atestacaoAppProperties,
                                               final AuditoriaService auditoriaService) {
        this.properties = Objects.requireNonNull(properties, "properties é obrigatório");
        this.atestacaoAppProperties = Objects.requireNonNull(
                atestacaoAppProperties, "atestacaoAppProperties é obrigatório");
        this.auditoriaService = Objects.requireNonNull(auditoriaService, "auditoriaService é obrigatório");
    }

    public AvaliacaoSegurancaAplicativoRealizada avaliar(final String operacao,
                                                         final String aplicacaoId,
                                                         final String plataformaEsperada,
                                                         final AvaliacaoSegurancaAplicativoComando requisicao,
                                                         final String sujeitoAuditoria) {
        Objects.requireNonNull(operacao, "operacao é obrigatória");
        Objects.requireNonNull(aplicacaoId, "aplicacaoId é obrigatório");
        Objects.requireNonNull(plataformaEsperada, "plataformaEsperada é obrigatória");
        Objects.requireNonNull(requisicao, "requisicao é obrigatória");
        if (!properties.isHabilitado()) {
            return new AvaliacaoSegurancaAplicativoRealizada(false, true, 0, List.of());
        }

        Set<String> sinaisCalculados = new LinkedHashSet<>();
        int score = 0;

        if (requisicao.rootOuJailbreak()) {
            score += PONTOS_ROOT_OU_JAILBREAK;
            sinaisCalculados.add("root_ou_jailbreak");
        }
        if (requisicao.debuggerDetectado()) {
            score += PONTOS_DEBUGGER;
            sinaisCalculados.add("debugger_detectado");
        }
        if (requisicao.hookingSuspeito()) {
            score += PONTOS_HOOKING;
            sinaisCalculados.add("hooking_suspeito");
        }
        if (requisicao.tamperSuspeito()) {
            score += PONTOS_TAMPER;
            sinaisCalculados.add("tamper_suspeito");
        }
        if (requisicao.riscoCapturaTela()) {
            score += PONTOS_CAPTURA_TELA;
            sinaisCalculados.add("captura_tela_ativa");
        }
        if (!requisicao.assinaturaValida()) {
            score += PONTOS_ASSINATURA_INVALIDA;
            sinaisCalculados.add("assinatura_invalida");
        }
        if (!requisicao.identidadeAplicativoValida()) {
            score += PONTOS_IDENTIDADE_APLICATIVO_INVALIDA;
            sinaisCalculados.add("identidade_aplicativo_invalida");
        }
        if (!equalsNormalizado(plataformaEsperada, requisicao.plataforma())) {
            score += PONTOS_PLATAFORMA_DIVERGENTE;
            sinaisCalculados.add("plataforma_divergente");
        }
        if (!isAplicacaoPermitida(aplicacaoId)) {
            score += PONTOS_APLICACAO_NAO_PERMITIDA;
            sinaisCalculados.add("aplicacao_id_nao_permitida");
        }

        correlacionarComAtestacao(plataformaEsperada, requisicao, sinaisCalculados);
        score += scoreCorrelacao(plataformaEsperada, requisicao);
        score = Math.min(score, SCORE_RISCO_MAXIMO);

        List<String> sinaisRecebidos = sanitizarSinaisRecebidos(requisicao.sinaisRisco());
        if (!sinaisRecebidos.isEmpty()) {
            sinaisCalculados.addAll(sinaisRecebidos);
        }

        List<String> sinaisOrdenados = List.copyOf(sinaisCalculados);
        auditoriaService.registrarEvento(
                "SEGURANCA_APP_" + operacao.toUpperCase(Locale.ROOT),
                normalizarTexto(sujeitoAuditoria),
                "aplicacaoId=" + normalizarTexto(aplicacaoId)
                        + ";plataforma=" + normalizarTexto(plataformaEsperada)
                        + ";provedor=" + normalizarTexto(requisicao.provedorAtestacao())
                        + ";scoreCalculado=" + score
                        + ";scoreInformadoCliente=" + requisicao.scoreRiscoLocal()
                        + ";sinais=" + sinaisOrdenados
        );

        boolean bloqueada = !properties.isModoObservacao() && score > properties.getScoreMaximoPermitido();
        if (bloqueada) {
            throw new SegurancaAplicativoReprovadaException(
                    "Não foi possível validar a segurança do aplicativo nesta operação.",
                    Map.of(
                            "aplicacaoId", normalizarTexto(aplicacaoId),
                            "scoreRisco", score
                    )
            );
        }

        return new AvaliacaoSegurancaAplicativoRealizada(
                bloqueada,
                properties.isModoObservacao(),
                score,
                sinaisOrdenados
        );
    }

    private void correlacionarComAtestacao(final String plataformaEsperada,
                                           final AvaliacaoSegurancaAplicativoComando requisicao,
                                           final Set<String> sinaisCalculados) {
        if ("ANDROID".equalsIgnoreCase(plataformaEsperada)) {
            String packageEsperado = atestacaoAppProperties.getGoogle().getPackageName();
            if (packageEsperado != null && !packageEsperado.isBlank()
                    && !equalsNormalizado(packageEsperado, requisicao.packageName())) {
                sinaisCalculados.add("package_name_divergente");
            }
            if (!normalizarTexto(requisicao.provedorAtestacao()).contains("GOOGLE")) {
                sinaisCalculados.add("provedor_android_divergente");
            }
            return;
        }
        if ("IOS".equalsIgnoreCase(plataformaEsperada)) {
            String bundleEsperado = atestacaoAppProperties.getApple().getBundleIdentifier();
            if (bundleEsperado != null && !bundleEsperado.isBlank()
                    && !equalsNormalizado(bundleEsperado, requisicao.bundleIdentifier())) {
                sinaisCalculados.add("bundle_identifier_divergente");
            }
            String teamEsperado = atestacaoAppProperties.getApple().getTeamIdentifier();
            if (teamEsperado != null && !teamEsperado.isBlank()
                    && !equalsNormalizado(teamEsperado, requisicao.teamIdentifier())) {
                sinaisCalculados.add("team_identifier_divergente");
            }
            if (!normalizarTexto(requisicao.provedorAtestacao()).contains("APPLE")) {
                sinaisCalculados.add("provedor_ios_divergente");
            }
        }
    }

    private int scoreCorrelacao(final String plataformaEsperada,
                                final AvaliacaoSegurancaAplicativoComando requisicao) {
        int score = 0;
        if ("ANDROID".equalsIgnoreCase(plataformaEsperada)) {
            String packageEsperado = atestacaoAppProperties.getGoogle().getPackageName();
            if (packageEsperado != null && !packageEsperado.isBlank()
                    && !equalsNormalizado(packageEsperado, requisicao.packageName())) {
                score += PONTOS_ATRIBUTO_ATESTACAO_DIVERGENTE;
            }
            if (!normalizarTexto(requisicao.provedorAtestacao()).contains("GOOGLE")) {
                score += PONTOS_PROVEDOR_ATESTACAO_DIVERGENTE;
            }
            return score;
        }
        if ("IOS".equalsIgnoreCase(plataformaEsperada)) {
            String bundleEsperado = atestacaoAppProperties.getApple().getBundleIdentifier();
            if (bundleEsperado != null && !bundleEsperado.isBlank()
                    && !equalsNormalizado(bundleEsperado, requisicao.bundleIdentifier())) {
                score += PONTOS_ATRIBUTO_ATESTACAO_DIVERGENTE;
            }
            String teamEsperado = atestacaoAppProperties.getApple().getTeamIdentifier();
            if (teamEsperado != null && !teamEsperado.isBlank()
                    && !equalsNormalizado(teamEsperado, requisicao.teamIdentifier())) {
                score += PONTOS_ATRIBUTO_ATESTACAO_DIVERGENTE;
            }
            if (!normalizarTexto(requisicao.provedorAtestacao()).contains("APPLE")) {
                score += PONTOS_PROVEDOR_ATESTACAO_DIVERGENTE;
            }
        }
        return score;
    }

    private boolean isAplicacaoPermitida(final String aplicacaoId) {
        List<String> permitidas = properties.getAplicacoesPermitidas();
        if (permitidas == null || permitidas.isEmpty()) {
            return true;
        }
        return permitidas.stream().anyMatch(item -> equalsNormalizado(item, aplicacaoId));
    }

    private List<String> sanitizarSinaisRecebidos(final List<String> sinaisRisco) {
        if (sinaisRisco == null || sinaisRisco.isEmpty()) {
            return List.of();
        }
        List<String> sanitizados = new ArrayList<>();
        for (String sinal : sinaisRisco) {
            String normalizado = normalizarTexto(sinal);
            if (!normalizado.isBlank()) {
                sanitizados.add(normalizado);
            }
        }
        return List.copyOf(sanitizados);
    }

    private boolean equalsNormalizado(final String esquerdo, final String direito) {
        return normalizarTexto(esquerdo).equalsIgnoreCase(normalizarTexto(direito));
    }

    private String normalizarTexto(final String valor) {
        return valor == null ? "" : valor.trim();
    }
}
