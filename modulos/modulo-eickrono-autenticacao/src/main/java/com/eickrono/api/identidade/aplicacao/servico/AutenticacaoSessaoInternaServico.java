package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSessaoInternaKeycloak;
import com.eickrono.api.identidade.aplicacao.porta.entrada.AutenticarSessaoInternaPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.AutenticacaoSessaoKeycloakPortaSaida;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class AutenticacaoSessaoInternaServico implements AutenticarSessaoInternaPortaEntrada {

    private final AutenticacaoSessaoKeycloakPortaSaida autenticacaoSessaoKeycloak;
    private final ConfiguracaoSessaoInternaKeycloak properties;
    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;

    public AutenticacaoSessaoInternaServico(final AutenticacaoSessaoKeycloakPortaSaida autenticacaoSessaoKeycloak,
                                            final ConfiguracaoSessaoInternaKeycloak properties,
                                            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak) {
        this.autenticacaoSessaoKeycloak = Objects.requireNonNull(
                autenticacaoSessaoKeycloak,
                "autenticacaoSessaoKeycloak é obrigatório"
        );
        this.properties = Objects.requireNonNull(properties, "properties é obrigatório");
        this.clienteAdministracaoCadastroKeycloak = Objects.requireNonNull(
                clienteAdministracaoCadastroKeycloak,
                "clienteAdministracaoCadastroKeycloak é obrigatório"
        );
    }

    @Override
    public SessaoInternaAutenticada autenticar(final String login, final String senha) {
        String loginNormalizado = Objects.requireNonNull(login, "login é obrigatório").trim().toLowerCase(Locale.ROOT);
        String senhaEfetiva = prepararSenhaEfetiva(loginNormalizado, Objects.requireNonNull(senha, "senha é obrigatória"));
        return autenticacaoSessaoKeycloak.autenticar(loginNormalizado, senhaEfetiva);
    }

    public void redefinirSenha(final String subjectRemoto, final String senhaPura) {
        clienteAdministracaoCadastroKeycloak.redefinirSenha(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto e obrigatorio"),
                Objects.requireNonNull(senhaPura, "senhaPura e obrigatoria")
        );
    }

    public CadastroKeycloakProvisionado criarUsuarioPendente(final String nomeCompleto,
                                                              final String usuarioAutenticacao,
                                                              final String emailPrincipal,
                                                              final String senhaPura) {
        return clienteAdministracaoCadastroKeycloak.criarUsuarioPendente(
                Objects.requireNonNull(nomeCompleto, "nomeCompleto é obrigatório"),
                Objects.requireNonNull(usuarioAutenticacao, "usuarioAutenticacao é obrigatório"),
                Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório"),
                Objects.requireNonNull(senhaPura, "senhaPura é obrigatória")
        );
    }

    public void confirmarEmailEAtivarUsuario(final String subjectRemoto,
                                             final String nomeCompleto,
                                             final LocalDate dataNascimento) {
        clienteAdministracaoCadastroKeycloak.confirmarEmailEAtivarUsuario(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"),
                Objects.requireNonNull(nomeCompleto, "nomeCompleto é obrigatório"),
                dataNascimento
        );
    }

    public void removerUsuarioPendente(final String subjectRemoto) {
        clienteAdministracaoCadastroKeycloak.removerUsuarioPendente(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório")
        );
    }

    public void encerrarSessoes(final String subjectRemoto) {
        clienteAdministracaoCadastroKeycloak.encerrarSessoesUsuario(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto e obrigatorio")
        );
    }

    public Optional<UsuarioCadastroKeycloakExistente> buscarUsuarioPorEmail(final String emailPrincipal) {
        return clienteAdministracaoCadastroKeycloak.buscarUsuarioPorEmail(
                Objects.requireNonNull(emailPrincipal, "emailPrincipal e obrigatorio")
        );
    }

    @Override
    public SessaoInternaAutenticada renovar(final String refreshToken, final String tokenDispositivo) {
        return autenticacaoSessaoKeycloak.renovar(
                Objects.requireNonNull(refreshToken, "refreshToken é obrigatório"),
                tokenDispositivo
        );
    }

    @Override
    public SessaoInternaAutenticada autenticarSocial(final String provedor, final String tokenExterno) {
        return autenticacaoSessaoKeycloak.autenticarSocial(
                Objects.requireNonNull(provedor, "provedor é obrigatório"),
                Objects.requireNonNull(tokenExterno, "tokenExterno é obrigatório")
        );
    }

    private String prepararSenhaEfetiva(final String loginNormalizado, final String senhaPura) {
        return clienteAdministracaoCadastroKeycloak.buscarUsuarioPorEmail(loginNormalizado)
                .map(UsuarioCadastroKeycloakExistente::createdTimestamp)
                .filter(createdTimestamp -> createdTimestamp > 0L)
                .map(createdTimestamp -> DerivacaoSenhaKeycloak.derivar(
                        senhaPura,
                        createdTimestamp,
                        properties.getPasswordPepper()))
                .orElse(senhaPura);
    }

}
