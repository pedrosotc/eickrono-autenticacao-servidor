package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Identifica uma instalação de aplicativo durante criação ou renovação de sessão.
 *
 * @param plataforma plataforma móvel ou cliente que executa a sessão
 * @param aplicacaoId identificador da aplicação cliente, quando informado
 * @param identificadorInstalacao identificador persistente da instalação
 * @param modelo modelo declarado pelo dispositivo
 * @param fabricante fabricante declarado pelo dispositivo
 * @param sistemaOperacional nome do sistema operacional
 * @param versaoSistema versão do sistema operacional
 * @param versaoApp versão do aplicativo cliente
 */
public record DispositivoSessaoComando(
        String plataforma,
        String aplicacaoId,
        String identificadorInstalacao,
        String modelo,
        String fabricante,
        String sistemaOperacional,
        String versaoSistema,
        String versaoApp) {
}
