package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Solicita planejamento ou execução da exclusão de um cadastro por produto.
 *
 * @param produto produto que contém o cadastro alvo
 * @param usuarioPublicoProduto identificador público do usuário no produto
 * @param perfilProdutoId identificador do perfil no produto
 * @param dryRun indica se deve somente planejar a operação
 * @param motivo justificativa auditável da exclusão
 * @param correlacaoId identifica um dry-run previamente aprovado
 */
public record ExclusaoCadastroProdutoComando(String produto, String usuarioPublicoProduto, String perfilProdutoId,
                                             boolean dryRun, String motivo, String correlacaoId) {
}
