package com.eickrono.api.identidade.adaptador.saida.persistencia;

import static org.assertj.core.api.Assertions.assertThat;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.CanalValidacaoTelefoneCadastro;
import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.EventoOfflineDispositivo;
import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.PerfilIdentidade;
import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import com.eickrono.api.identidade.dominio.modelo.StatusCodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.TipoPessoaCadastro;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import com.eickrono.api.identidade.adaptador.saida.atestacao.ChaveAppleAppAttest;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.mapping.PersistentClass;
import org.junit.jupiter.api.Test;

class MapeamentosJpaInfraestruturaTest {

    @Test
    void deveMapearEntidadesDePersistenciaComAnotacoesJpa() {
        StandardServiceRegistry registro = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                .build();

        try {
            MetadataSources fontes = new MetadataSources(registro)
                    .addAnnotatedClass(AuditoriaEventoIdentidadeJpa.class)
                    .addAnnotatedClass(CadastroContaJpa.class)
                    .addAnnotatedClass(ChaveAppleAppAttest.class)
                    .addAnnotatedClass(DesafioAtestacaoAppJpa.class)
                    .addAnnotatedClass(DispositivoIdentidadeJpa.class)
                    .addAnnotatedClass(EventoOfflineDispositivoJpa.class)
                    .addAnnotatedClass(FormaAcessoJpa.class)
                    .addAnnotatedClass(PerfilIdentidadeJpa.class)
                    .addAnnotatedClass(PessoaJpa.class)
                    .addAnnotatedClass(RecuperacaoSenhaJpa.class)
                    .addAnnotatedClass(RegistroDispositivoJpa.class)
                    .addAnnotatedClass(CodigoVerificacaoJpa.class)
                    .addAnnotatedClass(TokenDispositivoJpa.class)
                    .addAnnotatedClass(VinculoOrganizacionalJpa.class);
            var metadados = fontes.buildMetadata();

            PersistentClass auditoria = metadados.getEntityBinding(AuditoriaEventoIdentidadeJpa.class.getName());
            PersistentClass cadastroConta = metadados.getEntityBinding(CadastroContaJpa.class.getName());
            PersistentClass chaveApple = metadados.getEntityBinding(ChaveAppleAppAttest.class.getName());
            PersistentClass desafio = metadados.getEntityBinding(DesafioAtestacaoAppJpa.class.getName());
            PersistentClass dispositivo = metadados.getEntityBinding(DispositivoIdentidadeJpa.class.getName());
            PersistentClass eventoOffline = metadados.getEntityBinding(EventoOfflineDispositivoJpa.class.getName());
            PersistentClass formaAcesso = metadados.getEntityBinding(FormaAcessoJpa.class.getName());
            PersistentClass pessoa = metadados.getEntityBinding(PessoaJpa.class.getName());
            PersistentClass token = metadados.getEntityBinding(TokenDispositivoJpa.class.getName());
            PersistentClass registroDispositivo = metadados.getEntityBinding(RegistroDispositivoJpa.class.getName());
            PersistentClass codigoVerificacao = metadados.getEntityBinding(CodigoVerificacaoJpa.class.getName());
            PersistentClass perfil = metadados.getEntityBinding(PerfilIdentidadeJpa.class.getName());
            PersistentClass recuperacaoSenha = metadados.getEntityBinding(RecuperacaoSenhaJpa.class.getName());
            PersistentClass vinculo = metadados.getEntityBinding(VinculoOrganizacionalJpa.class.getName());

            assertThat(auditoria.getTable().getName()).isEqualTo("auditoria_eventos_identidade");
            assertThat(cadastroConta.getTable().getName()).isEqualTo("cadastros_conta");
            assertThat(chaveApple.getTable().getName()).isEqualTo("apple_app_attest_chaves");
            assertThat(desafio.getTable().getName()).isEqualTo("atestacoes_app_desafios");
            assertThat(dispositivo.getTable().getName()).isEqualTo("dispositivos_identidade");
            assertThat(eventoOffline.getTable().getName()).isEqualTo("eventos_offline_dispositivo");
            assertThat(formaAcesso.getTable().getName()).isEqualTo("pessoas_formas_acesso");
            assertThat(pessoa.getTable().getName()).isEqualTo("pessoas_identidade");
            assertThat(token.getTable().getName()).isEqualTo("token_dispositivo");
            assertThat(registroDispositivo.getTable().getName()).isEqualTo("registro_dispositivo");
            assertThat(codigoVerificacao.getTable().getName()).isEqualTo("codigo_verificacao");
            assertThat(perfil.getTable().getName()).isEqualTo("perfis_identidade");
            assertThat(recuperacaoSenha.getTable().getName()).isEqualTo("recuperacoes_senha");
            assertThat(vinculo.getTable().getName()).isEqualTo("vinculos_organizacionais");
            assertThat(auditoria.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(cadastroConta.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(chaveApple.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(desafio.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(dispositivo.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(eventoOffline.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(formaAcesso.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(pessoa.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(token.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(registroDispositivo.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(codigoVerificacao.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(perfil.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(recuperacaoSenha.getIdentifierProperty().getName()).isEqualTo("id");
            assertThat(vinculo.getIdentifierProperty().getName()).isEqualTo("id");
        } finally {
            StandardServiceRegistryBuilder.destroy(registro);
        }
    }

    @Test
    void deveRestaurarTodoEstadoDaRecuperacaoDeSenhaPersistida() {
        OffsetDateTime inicio = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        var original = new RecuperacaoSenha(
                UUID.randomUUID(),
                "usuario-123",
                "ana@example.com",
                "a".repeat(64),
                inicio,
                inicio.plusHours(1),
                inicio,
                inicio
        );
        original.registrarTentativaConfirmacao(inicio.plusMinutes(1));
        original.atualizarCodigoEmail("b".repeat(64), inicio.plusMinutes(2), inicio.plusHours(2), inicio.plusMinutes(2));
        original.registrarTentativaConfirmacao(inicio.plusMinutes(3));
        original.marcarCodigoConfirmado(inicio.plusMinutes(4));
        original.marcarSenhaRedefinida(inicio.plusMinutes(5));

        var restaurada = new RecuperacaoSenhaJpa(original).paraDominio();

        assertThat(restaurada.getFluxoId()).isEqualTo(original.getFluxoId());
        assertThat(restaurada.getSubjectRemoto()).isEqualTo(original.getSubjectRemoto());
        assertThat(restaurada.getEmailPrincipal()).isEqualTo(original.getEmailPrincipal());
        assertThat(restaurada.getCodigoEmailHash()).isEqualTo(original.getCodigoEmailHash());
        assertThat(restaurada.getCodigoEmailGeradoEm()).isEqualTo(original.getCodigoEmailGeradoEm());
        assertThat(restaurada.getCodigoEmailExpiraEm()).isEqualTo(original.getCodigoEmailExpiraEm());
        assertThat(restaurada.getProtocoloSuporte()).isEqualTo(original.getProtocoloSuporte());
        assertThat(restaurada.getTentativasConfirmacaoEmail()).isEqualTo(original.getTentativasConfirmacaoEmail());
        assertThat(restaurada.getReenviosEmail()).isEqualTo(original.getReenviosEmail());
        assertThat(restaurada.getCodigoConfirmadoEm()).isEqualTo(original.getCodigoConfirmadoEm());
        assertThat(restaurada.getSenhaRedefinidaEm()).isEqualTo(original.getSenhaRedefinidaEm());
        assertThat(restaurada.getCriadoEm()).isEqualTo(original.getCriadoEm());
        assertThat(restaurada.getAtualizadoEm()).isEqualTo(original.getAtualizadoEm());
    }

    @Test
    void devePreservarColecoesAoAtualizarEMapearPerfilLegado() {
        OffsetDateTime atualizadoEm = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        PerfilIdentidadeJpa entidade = new PerfilIdentidadeJpa(new PerfilIdentidade(
                "sub-123", "ana@example.com", "Ana", Set.of("CLIENTE"), Set.of("ROLE_CLIENTE"), atualizadoEm));
        PerfilIdentidade alterado = new PerfilIdentidade(
                "sub-123", "ana.nova@example.com", "Ana Nova", Set.of("ADMIN"), Set.of("ROLE_ADMIN"),
                atualizadoEm.plusMinutes(1));

        entidade.atualizar(alterado);
        PerfilIdentidade restaurado = entidade.paraDominio();

        assertThat(restaurado.getEmail()).isEqualTo("ana.nova@example.com");
        assertThat(restaurado.getNome()).isEqualTo("Ana Nova");
        assertThat(restaurado.getPerfis()).containsExactly("ADMIN");
        assertThat(restaurado.getPapeis()).containsExactly("ROLE_ADMIN");
        assertThat(restaurado.getAtualizadoEm()).isEqualTo(atualizadoEm.plusMinutes(1));
    }

    @Test
    void deveRestaurarEstadoCompletoDoDispositivoIdentidade() {
        OffsetDateTime criadoEm = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        OffsetDateTime tokenEmitidoEm = criadoEm.plusMinutes(1);
        DispositivoIdentidade original = DispositivoIdentidade.restaurar(
                17L, "sub-123", 42L, "fingerprint", "IOS", "1.0", "chave-publica",
                StatusDispositivoIdentidade.ATIVO, criadoEm, criadoEm, null);
        DispositivoIdentidadeJpa entidade = new DispositivoIdentidadeJpa(original);
        original.registrarTokenEmitido(tokenEmitidoEm);
        original.atualizarMetadados("ANDROID", "2.0", "nova-chave", tokenEmitidoEm.plusMinutes(1));

        entidade.atualizar(original);
        DispositivoIdentidade restaurado = entidade.paraDominio();

        assertThat(restaurado.getId()).isEqualTo(17L);
        assertThat(restaurado.getUsuarioSub()).isEqualTo("sub-123");
        assertThat(restaurado.getPessoaIdPerfil()).contains(42L);
        assertThat(restaurado.getFingerprint()).isEqualTo("fingerprint");
        assertThat(restaurado.getPlataforma()).isEqualTo("ANDROID");
        assertThat(restaurado.getVersaoAplicativo()).contains("2.0");
        assertThat(restaurado.getChavePublica()).contains("nova-chave");
        assertThat(restaurado.getStatus()).isEqualTo(StatusDispositivoIdentidade.ATIVO);
        assertThat(restaurado.getCriadoEm()).isEqualTo(criadoEm);
        assertThat(restaurado.getAtualizadoEm()).isEqualTo(tokenEmitidoEm.plusMinutes(1));
        assertThat(restaurado.getUltimoTokenEmitidoEm()).contains(tokenEmitidoEm);
    }

    @Test
    void deveRestaurarTodoEstadoDaFormaDeAcessoPersistida() {
        OffsetDateTime criadoEm = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        Pessoa pessoa = new Pessoa("sub-ana", "ana@example.com", "Ana", Set.of("CLIENTE"),
                Set.of("ROLE_CLIENTE"), criadoEm);
        FormaAcesso original = FormaAcesso.restaurar(
                42L,
                pessoa,
                TipoFormaAcesso.SOCIAL,
                "google",
                "ana.google",
                true,
                criadoEm,
                criadoEm.plusMinutes(1),
                "Ana Silva",
                "https://example.com/avatar.png",
                criadoEm.plusMinutes(2)
        );

        FormaAcesso restaurada = new FormaAcessoJpa(original, new PessoaJpa(pessoa)).paraDominio();

        assertThat(restaurada.getId()).isEqualTo(original.getId());
        assertThat(restaurada.getPessoa().getId()).isEqualTo(pessoa.getId());
        assertThat(restaurada.getPessoa().getSub()).isEqualTo(pessoa.getSub());
        assertThat(restaurada.getTipo()).isEqualTo(original.getTipo());
        assertThat(restaurada.getProvedor()).isEqualTo(original.getProvedor());
        assertThat(restaurada.getIdentificador()).isEqualTo(original.getIdentificador());
        assertThat(restaurada.isPrincipal()).isEqualTo(original.isPrincipal());
        assertThat(restaurada.getCriadoEm()).isEqualTo(original.getCriadoEm());
        assertThat(restaurada.getVerificadoEm()).isEqualTo(original.getVerificadoEm());
        assertThat(restaurada.getNomeExibicaoExterno()).isEqualTo(original.getNomeExibicaoExterno());
        assertThat(restaurada.getUrlAvatarExterno()).isEqualTo(original.getUrlAvatarExterno());
        assertThat(restaurada.getAvatarExternoAtualizadoEm()).isEqualTo(original.getAvatarExternoAtualizadoEm());
    }

    @Test
    void devePreservarTodoEstadoDaPessoaAoMapearEAtualizar() {
        OffsetDateTime atualizadoEm = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        Pessoa original = Pessoa.restaurar(
                17L, "sub-ana", "ana@example.com", "Ana", Set.of("CLIENTE"), Set.of("ROLE_CLIENTE"), atualizadoEm);
        PessoaJpa entidade = new PessoaJpa(original);
        Pessoa atualizada = Pessoa.restaurar(
                17L, "sub-ana", "ana.nova@example.com", "Ana Nova", Set.of("ADMIN"),
                Set.of("ROLE_ADMIN"), atualizadoEm.plusMinutes(1));

        entidade.atualizar(atualizada);
        Pessoa restaurada = entidade.paraDominio();

        assertThat(restaurada.getId()).isEqualTo(17L);
        assertThat(restaurada.getSub()).isEqualTo("sub-ana");
        assertThat(restaurada.getEmail()).isEqualTo("ana.nova@example.com");
        assertThat(restaurada.getNome()).isEqualTo("Ana Nova");
        assertThat(restaurada.getPerfis()).containsExactly("ADMIN");
        assertThat(restaurada.getPapeis()).containsExactly("ROLE_ADMIN");
        assertThat(restaurada.getAtualizadoEm()).isEqualTo(atualizadoEm.plusMinutes(1));
    }

    @Test
    void deveMapearEventoOfflineEManterSuasReferencias() {
        OffsetDateTime agora = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        RegistroDispositivo registro = new RegistroDispositivo(
                UUID.randomUUID(), "sub-123", "ana@example.com", null, "fingerprint", "IOS", null, null,
                StatusRegistroDispositivo.CONFIRMADO, agora.minusHours(1), agora.plusHours(1));
        DispositivoIdentidade dispositivo = DispositivoIdentidade.restaurar(
                55L, "sub-123", null, "fingerprint", "IOS", null, null,
                StatusDispositivoIdentidade.ATIVO, agora, agora, null);
        TokenDispositivo token = new TokenDispositivo(
                UUID.randomUUID(), registro, dispositivo, "hash-token", StatusTokenDispositivo.ATIVO,
                agora, agora.plusHours(1));
        var original = new EventoOfflineDispositivo(
                UUID.randomUUID(), dispositivo, token, TipoEventoOfflineDispositivo.MODO_OFFLINE_ATIVADO,
                "evento", agora.minusMinutes(1), agora);

        var restaurado = new EventoOfflineDispositivoJpa(
                original,
                new DispositivoIdentidadeJpa(dispositivo),
                new TokenDispositivoJpa(
                        token, new RegistroDispositivoJpa(registro), new DispositivoIdentidadeJpa(dispositivo)))
                .paraDominio();

        assertThat(restaurado.getId()).isEqualTo(original.getId());
        assertThat(restaurado.getDispositivo().getId()).isEqualTo(dispositivo.getId());
        assertThat(restaurado.getDispositivo().getFingerprint()).isEqualTo(dispositivo.getFingerprint());
        assertThat(restaurado.getToken()).hasValueSatisfying(tokenRestaurado -> {
            assertThat(tokenRestaurado.getId()).isEqualTo(token.getId());
            assertThat(tokenRestaurado.getTokenHash()).isEqualTo(token.getTokenHash());
        });
        assertThat(restaurado.getTipoEvento()).isEqualTo(original.getTipoEvento());
        assertThat(restaurado.getDetalhes()).contains("evento");
        assertThat(restaurado.getOcorridoEm()).isEqualTo(original.getOcorridoEm());
        assertThat(restaurado.getRegistradoEm()).isEqualTo(original.getRegistradoEm());
    }

    @Test
    void deveRestaurarTodoEstadoDoTokenPersistido() {
        OffsetDateTime emitidoEm = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        RegistroDispositivo registro = new RegistroDispositivo(
                UUID.randomUUID(), "sub-123", "ana@example.com", null, "fingerprint", "IOS", null, null,
                StatusRegistroDispositivo.CONFIRMADO, emitidoEm.minusHours(1), emitidoEm.plusDays(1));
        DispositivoIdentidade dispositivo = DispositivoIdentidade.restaurar(
                55L, "sub-123", null, "fingerprint", "IOS", null, null, StatusDispositivoIdentidade.ATIVO,
                emitidoEm.minusHours(1), emitidoEm, null);
        TokenDispositivo original = new TokenDispositivo(
                UUID.randomUUID(), registro, dispositivo, "hash-token", StatusTokenDispositivo.ATIVO,
                emitidoEm, emitidoEm.plusHours(1));
        original.revogar(MotivoRevogacaoToken.SOLICITACAO_CLIENTE, emitidoEm.plusMinutes(5));

        TokenDispositivo restaurado = new TokenDispositivoJpa(
                original,
                new RegistroDispositivoJpa(registro),
                new DispositivoIdentidadeJpa(dispositivo)).paraDominio();

        assertThat(restaurado.getId()).isEqualTo(original.getId());
        assertThat(restaurado.getRegistro().getId()).isEqualTo(registro.getId());
        assertThat(restaurado.getDispositivo()).hasValueSatisfying(dispositivoRestaurado -> {
            assertThat(dispositivoRestaurado.getId()).isEqualTo(dispositivo.getId());
            assertThat(dispositivoRestaurado.getFingerprint()).isEqualTo(dispositivo.getFingerprint());
        });
        assertThat(restaurado.getTokenHash()).isEqualTo(original.getTokenHash());
        assertThat(restaurado.getStatus()).isEqualTo(StatusTokenDispositivo.REVOGADO);
        assertThat(restaurado.getEmitidoEm()).isEqualTo(original.getEmitidoEm());
        assertThat(restaurado.getExpiraEm()).isEqualTo(original.getExpiraEm());
        assertThat(restaurado.getRevogadoEm()).isEqualTo(original.getRevogadoEm());
        assertThat(restaurado.getMotivoRevogacao()).isEqualTo(original.getMotivoRevogacao());
    }

    @Test
    void devePreservarEstadoDoRegistroEDosCodigosAoAtualizar() {
        OffsetDateTime criadoEm = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        RegistroDispositivo original = new RegistroDispositivo(
                UUID.randomUUID(), "sub-123", 42L, "ana@example.com", "+5511999990000", "fingerprint",
                "IOS", "1.2.3", "chave-publica", StatusRegistroDispositivo.PENDENTE,
                criadoEm, criadoEm.plusHours(1));
        CodigoVerificacao codigo = new CodigoVerificacao(
                UUID.randomUUID(), CanalVerificacao.EMAIL, "ana@example.com", "hash-codigo",
                5, 4, StatusCodigoVerificacao.PENDENTE, criadoEm, criadoEm.plusMinutes(30));
        original.adicionarCodigo(codigo);
        codigo.registrarTentativaInvalida();
        codigo.atualizarCodigo("novo-hash", criadoEm.plusMinutes(1), criadoEm.plusMinutes(31));
        codigo.marcarComoConfirmado(criadoEm.plusMinutes(2));
        original.definirStatus(StatusRegistroDispositivo.CONFIRMADO, criadoEm.plusMinutes(2));
        original.incrementarReenvios();

        RegistroDispositivo restaurado = new RegistroDispositivoJpa(original).paraDominio();
        CodigoVerificacao codigoRestaurado = restaurado.codigoPorCanal(CanalVerificacao.EMAIL).orElseThrow();

        assertThat(restaurado.getId()).isEqualTo(original.getId());
        assertThat(restaurado.getUsuarioSub()).contains("sub-123");
        assertThat(restaurado.getPessoaIdPerfil()).contains(42L);
        assertThat(restaurado.getTelefone()).contains("+5511999990000");
        assertThat(restaurado.getStatus()).isEqualTo(StatusRegistroDispositivo.CONFIRMADO);
        assertThat(restaurado.getConfirmadoEm()).contains(criadoEm.plusMinutes(2));
        assertThat(restaurado.getReenvios()).isEqualTo(1);
        assertThat(codigoRestaurado.getId()).isEqualTo(codigo.getId());
        assertThat(codigoRestaurado.getRegistro()).isSameAs(restaurado);
        assertThat(codigoRestaurado.getCodigoHash()).isEqualTo("novo-hash");
        assertThat(codigoRestaurado.getTentativas()).isEqualTo(0);
        assertThat(codigoRestaurado.getReenvios()).isEqualTo(1);
        assertThat(codigoRestaurado.getStatus()).isEqualTo(StatusCodigoVerificacao.CONFIRMADO);
        assertThat(codigoRestaurado.getConfirmadoEm()).contains(criadoEm.plusMinutes(2));
        assertThat(codigoRestaurado.getExpiraEm()).isEqualTo(criadoEm.plusMinutes(31));
    }

    @Test
    void deveRestaurarTodoEstadoDoCadastroPersistido() {
        OffsetDateTime inicio = OffsetDateTime.parse("2026-11-27T10:00:00Z");
        CadastroConta original = new CadastroConta(
                UUID.randomUUID(),
                "sub-ana",
                TipoPessoaCadastro.FISICA,
                "Ana Silva",
                "Ana Consultoria",
                "ana",
                SexoPessoaCadastro.FEMININO,
                "BR",
                LocalDate.parse("1990-05-12"),
                "ana@example.com",
                "+5511999990000",
                CanalValidacaoTelefoneCadastro.SMS,
                "a".repeat(64),
                inicio,
                inicio.plusHours(1),
                "thimisu",
                "192.0.2.1",
                "app/1.0",
                inicio,
                inicio
        );
        original.definirProvisionamentoPerfil(42L, "cliente-thimisu", inicio.plusMinutes(1));
        original.registrarTentativaConfirmacao(inicio.plusMinutes(2));
        original.atualizarCodigoEmail("b".repeat(64), inicio.plusMinutes(3), inicio.plusHours(2), inicio.plusMinutes(3));
        original.marcarEmailConfirmado(inicio.plusMinutes(4));

        CadastroConta restaurado = new CadastroContaJpa(original).paraDominio();

        assertThat(restaurado.getCadastroId()).isEqualTo(original.getCadastroId());
        assertThat(restaurado.getSubjectRemoto()).isEqualTo(original.getSubjectRemoto());
        assertThat(restaurado.getPessoaIdPerfil()).isEqualTo(original.getPessoaIdPerfil());
        assertThat(restaurado.getPerfilSistemaId()).isEqualTo(original.getPerfilSistemaId());
        assertThat(restaurado.getTipoPessoa()).isEqualTo(original.getTipoPessoa());
        assertThat(restaurado.getNomeCompleto()).isEqualTo(original.getNomeCompleto());
        assertThat(restaurado.getNomeFantasia()).isEqualTo(original.getNomeFantasia());
        assertThat(restaurado.getUsuario()).isEqualTo(original.getUsuario());
        assertThat(restaurado.getSexo()).isEqualTo(original.getSexo());
        assertThat(restaurado.getPaisNascimento()).isEqualTo(original.getPaisNascimento());
        assertThat(restaurado.getDataNascimento()).isEqualTo(original.getDataNascimento());
        assertThat(restaurado.getEmailPrincipal()).isEqualTo(original.getEmailPrincipal());
        assertThat(restaurado.getTelefonePrincipal()).isEqualTo(original.getTelefonePrincipal());
        assertThat(restaurado.getCanalValidacaoTelefone()).isEqualTo(original.getCanalValidacaoTelefone());
        assertThat(restaurado.getStatus()).isEqualTo(StatusCadastroConta.EMAIL_CONFIRMADO);
        assertThat(restaurado.getCodigoEmailHash()).isEqualTo(original.getCodigoEmailHash());
        assertThat(restaurado.getCodigoEmailGeradoEm()).isEqualTo(original.getCodigoEmailGeradoEm());
        assertThat(restaurado.getCodigoEmailExpiraEm()).isEqualTo(original.getCodigoEmailExpiraEm());
        assertThat(restaurado.getProtocoloSuporte()).isEqualTo(original.getProtocoloSuporte());
        assertThat(restaurado.getTentativasConfirmacaoEmail()).isEqualTo(1);
        assertThat(restaurado.getReenviosEmail()).isEqualTo(1);
        assertThat(restaurado.getEmailConfirmadoEm()).isEqualTo(original.getEmailConfirmadoEm());
        assertThat(restaurado.getSistemaSolicitante()).isEqualTo(original.getSistemaSolicitante());
        assertThat(restaurado.getIpSolicitante()).isEqualTo(original.getIpSolicitante());
        assertThat(restaurado.getUserAgentSolicitante()).isEqualTo(original.getUserAgentSolicitante());
        assertThat(restaurado.getCriadoEm()).isEqualTo(original.getCriadoEm());
        assertThat(restaurado.getAtualizadoEm()).isEqualTo(original.getAtualizadoEm());
    }
}
