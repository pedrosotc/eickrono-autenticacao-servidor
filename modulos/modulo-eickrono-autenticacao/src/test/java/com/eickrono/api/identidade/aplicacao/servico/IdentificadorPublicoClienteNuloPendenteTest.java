package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IdentificadorPublicoClienteNuloPendenteTest {

    @Test
    @DisplayName("baseline pulado deve ter reparo incremental sem sobrescrever parametros")
    void baselinePuladoDeveTerReparoIncrementalSemSobrescreverParametros()
            throws IOException {
        String reparo = lerArquivo("src/main/resources/db/migration-comum/"
                + "V44__reconciliar_historicos_autenticacao.sql");

        assertThat(reparo)
                .contains("CREATE TABLE IF NOT EXISTS autenticacao.pendencias_integracao_produto")
                .contains("CREATE TABLE IF NOT EXISTS autenticacao.parametros_scheduler_integracao_produto")
                .contains("CREATE TABLE IF NOT EXISTS autenticacao.controles_integracao_produto")
                .contains("ON CONFLICT (id) DO NOTHING")
                .doesNotContain("ON CONFLICT (id) DO UPDATE");
    }

    @Test
    @DisplayName("vinculo multiapp nulo deve ter migracao corretiva no schema legado configurado")
    void vinculoMultiappNuloDeveTerMigracaoCorretivaNoSchemaLegadoConfigurado()
            throws IOException {
        String corretiva = lerArquivo("src/main/resources/db/migration-autenticacao/"
                + "V13__corrigir_identificador_publico_cliente_vinculos_multiapp.sql");

        assertThat(corretiva)
                .contains("UPDATE autenticacao.usuarios_clientes_ecossistema vinculo")
                .contains("JOIN ${schemaLegado}.cadastros_conta cadastro_legacy")
                .contains("cadastro_legacy.usuario")
                .contains("vinculo.identificador_publico_cliente IS NULL")
                .contains("BTRIM(vinculo.identificador_publico_cliente) = ''");
    }

    @Test
    @DisplayName("trilha compacta nao deve reativar scheduler configurado")
    void trilhaCompactaNaoDeveReativarSchedulerConfigurado() throws IOException {
        String migracao = lerArquivo("src/main/resources/db/migration-autenticacao/"
                + "V1__criar_fila_pendencias_integracao_produto.sql");

        assertThat(migracao)
                .contains("ON CONFLICT (id) DO NOTHING")
                .doesNotContain("ON CONFLICT (id) DO UPDATE");
    }

    @Test
    @DisplayName("entidades legadas devem receber vinculos e protocolos no schema configurado")
    void entidadesLegadasDevemUsarSchemaConfigurado() throws IOException {
        String vinculos = lerArquivo("src/main/resources/db/migration-autenticacao/"
                + "V5__criar_tabela_vinculos_organizacionais.sql");
        String protocolos = lerArquivo("src/main/resources/db/migration-autenticacao/"
                + "V6__adicionar_protocolo_suporte_a_fluxos_publicos.sql");

        assertThat(vinculos)
                .contains("${schemaLegado}.vinculos_organizacionais")
                .doesNotContain("autenticacao.vinculos_organizacionais");
        assertThat(protocolos)
                .contains("${schemaLegado}.cadastros_conta")
                .contains("MD5(cadastro_id::TEXT)")
                .contains("${schemaLegado}.recuperacoes_senha")
                .contains("MD5(fluxo_id::TEXT)")
                .doesNotContain("ALTER TABLE autenticacao.cadastros_conta")
                .doesNotContain("ALTER TABLE autenticacao.recuperacoes_senha");
    }

    @Test
    @DisplayName("avatar social deve ter id distinto por vinculo de cliente")
    void avatarSocialDeveTerIdDistintoPorVinculoDeCliente() throws IOException {
        String migracao = lerArquivo("src/main/resources/db/migration-autenticacao/"
                + "V8__criar_modelo_canonico_avatar_usuario.sql");

        assertThat(migracao)
                .contains("usuario_cliente.id::TEXT || ':' || forma.id::TEXT")
                .doesNotContain("'identidade.avatar_usuario:social:' || forma.id::TEXT");
    }

    @Test
    @DisplayName("definir avatar social nao deve passar pelo vinculo multiapp sem identificador publico")
    void definirAvatarSocialNaoDeveChamarVinculoProjetoSemIdentificadorPublicoCliente()
            throws IOException {
        String fonte = lerAvatarSocialProjetoJdbc();

        assertThat(fonte)
                .doesNotContainPattern("(?s)public void definirAvatarSocial.*assegurarVinculoProjeto\\("
                        + "\\s*usuarioId,\\s*Objects\\.requireNonNull\\(subRemoto");
    }

    @Test
    @DisplayName("definir avatar por URL nao deve passar pelo vinculo multiapp sem identificador publico")
    void definirAvatarUrlNaoDeveChamarVinculoProjetoSemIdentificadorPublicoCliente()
            throws IOException {
        String fonte = lerAvatarSocialProjetoJdbc();

        assertThat(fonte)
                .doesNotContainPattern("(?s)public void definirAvatarUrl.*assegurarVinculoProjeto\\("
                        + "\\s*usuarioId,\\s*Objects\\.requireNonNull\\(subRemoto");
    }

    @Test
    @DisplayName("limpar avatar preferido nao deve passar pelo vinculo multiapp sem identificador publico")
    void limparAvatarPreferidoNaoDeveChamarVinculoProjetoSemIdentificadorPublicoCliente()
            throws IOException {
        String fonte = lerAvatarSocialProjetoJdbc();

        assertThat(fonte)
                .doesNotContainPattern("(?s)public void limparAvatarPreferido.*assegurarVinculoProjeto\\("
                        + "\\s*usuarioId,\\s*Objects\\.requireNonNull\\(subRemoto");
    }

    private static String lerAvatarSocialProjetoJdbc() throws IOException {
        return lerArquivo("src/main/java/com/eickrono/api/identidade/adaptador/saida/persistencia/"
                + "AvatarSocialProjetoJdbc.java");
    }

    private static String lerArquivo(final String caminhoRelativoModulo) throws IOException {
        return Files.readString(Path.of(caminhoRelativoModulo));
    }
}
