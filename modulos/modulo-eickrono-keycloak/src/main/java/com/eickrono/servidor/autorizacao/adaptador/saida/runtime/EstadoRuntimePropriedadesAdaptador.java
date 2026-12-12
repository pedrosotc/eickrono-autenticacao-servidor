package com.eickrono.servidor.autorizacao.adaptador.saida.runtime;

import com.eickrono.servidor.autorizacao.aplicacao.porta.saida.EstadoRuntimePortaSaida;
import com.eickrono.servidor.autorizacao.dominio.modelo.EstadoRuntime;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

/**
 * Adaptador de saída que obtém metadados do runtime no classpath do artefato.
 *
 * <p>O adaptador encapsula a leitura do arquivo de propriedades filtrado pelo
 * Maven e converte seus valores no modelo puro de domínio. Falhas de I/O ou
 * ausência do recurso retornam valores de fallback, preservando a
 * disponibilidade da consulta operacional.</p>
 */
public final class EstadoRuntimePropriedadesAdaptador
        implements EstadoRuntimePortaSaida {

    private static final String STATUS_OK = "ok";
    private static final String DESCONHECIDO = "desconhecida";
    private static final String RECURSO = "/eickrono-autenticacao-servidor-versao.properties";
    private static final String CHAVE_SERVICO = "servico";
    private static final String CHAVE_VERSAO = "versao";
    private static final String CHAVE_BUILD_TIME = "buildTime";

    /**
     * Carrega, normaliza e converte os metadados disponíveis no classpath.
     *
     * @return estado de runtime com fallback textual para propriedades ausentes.
     */
    @Override
    public EstadoRuntime carregar() {
        final Properties propriedades = carregarPropriedades();
        return new EstadoRuntime(
                valorOuDesconhecido(propriedades.getProperty(CHAVE_SERVICO)),
                STATUS_OK,
                valorOuDesconhecido(propriedades.getProperty(CHAVE_VERSAO)),
                valorOuDesconhecido(propriedades.getProperty(CHAVE_BUILD_TIME)));
    }

    /**
     * Lê as propriedades técnicas sem propagar indisponibilidade do classpath.
     *
     * @return propriedades lidas ou uma instância vazia quando o recurso falhar.
     */
    private Properties carregarPropriedades() {
        final Properties propriedades = new Properties();
        try (InputStream inputStream = getClass().getResourceAsStream(RECURSO)) {
            if (inputStream != null) {
                propriedades.load(inputStream);
            }
        } catch (final IOException ignored) {
            // Descarta leitura parcial e faz a resposta pública usar os fallbacks.
            propriedades.clear();
        }
        return propriedades;
    }

    /**
     * Normaliza uma propriedade textual ou devolve o fallback operacional.
     *
     * @param valor conteúdo opcional lido do arquivo de propriedades.
     * @return valor sem espaços ou {@value #DESCONHECIDO} quando ausente/vazio.
     */
    private static String valorOuDesconhecido(final String valor) {
        final String valorNormalizado = Objects.requireNonNullElse(valor, "").trim();
        return valorNormalizado.isEmpty() ? DESCONHECIDO : valorNormalizado;
    }
}
