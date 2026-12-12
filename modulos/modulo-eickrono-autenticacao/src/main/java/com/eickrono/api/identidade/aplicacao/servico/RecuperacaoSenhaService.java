package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;

import com.eickrono.api.identidade.aplicacao.excecao.RecuperacaoSenhaException;
import com.eickrono.api.identidade.aplicacao.excecao.RecuperacaoSenhaException.Tipo;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.ConfirmacaoCodigoRecuperacaoSenhaRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.RecuperacaoSenhaIniciada;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import com.eickrono.api.identidade.aplicacao.porta.saida.RecuperacaoSenhaRepositorioPortaSaida;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
public class RecuperacaoSenhaService {

    private static final int COMPRIMENTO_MINIMO_SENHA = 8;
    private static final int BASE_DECIMAL = 10;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RecuperacaoSenhaRepositorioPortaSaida recuperacaoSenhaRepositorio;
    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    private final CanalEnvioCodigoRecuperacaoSenhaEmail canalEnvioCodigoRecuperacaoSenhaEmail;
    private final ConfiguracaoDispositivo dispositivoProperties;
    private final Clock clock;
    private final HmacSha256PortaSaida hmacSha256;
    private final TokenDispositivoService tokenDispositivoService;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService;
    private final LogAplicacaoPortaSaida logAplicacao;
    private final HexFormat hexFormat = HexFormat.of();

    public RecuperacaoSenhaService(final RecuperacaoSenhaRepositorioPortaSaida recuperacaoSenhaRepositorio,
                                   final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                   final CanalEnvioCodigoRecuperacaoSenhaEmail canalEnvioCodigoRecuperacaoSenhaEmail,
                                   final ConfiguracaoDispositivo dispositivoProperties,
                                   final Clock clock,
                                   final HmacSha256PortaSaida hmacSha256,
                                   final TokenDispositivoService tokenDispositivoService,
                                   final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
                                   final LogAplicacaoPortaSaida logAplicacao) {
        this.recuperacaoSenhaRepositorio = Objects.requireNonNull(
                recuperacaoSenhaRepositorio, "recuperacaoSenhaRepositorio é obrigatório");
        this.clienteAdministracaoCadastroKeycloak = Objects.requireNonNull(
                clienteAdministracaoCadastroKeycloak, "clienteAdministracaoCadastroKeycloak é obrigatório");
        this.canalEnvioCodigoRecuperacaoSenhaEmail = Objects.requireNonNull(
                canalEnvioCodigoRecuperacaoSenhaEmail, "canalEnvioCodigoRecuperacaoSenhaEmail é obrigatório");
        this.dispositivoProperties = Objects.requireNonNull(dispositivoProperties, "dispositivoProperties é obrigatório");
        this.clock = Objects.requireNonNull(clock, "clock é obrigatório");
        this.hmacSha256 = Objects.requireNonNull(hmacSha256, "hmacSha256 é obrigatório");
        this.tokenDispositivoService = Objects.requireNonNull(tokenDispositivoService, "tokenDispositivoService é obrigatório");
        this.sincronizacaoModeloMultiappService = sincronizacaoModeloMultiappService;
        this.logAplicacao = Objects.requireNonNull(logAplicacao, "logAplicacao é obrigatório");
    }

    public RecuperacaoSenhaIniciada iniciar(final String emailPrincipal) {
        String emailNormalizado = obrigatorio(emailPrincipal, "emailPrincipal").toLowerCase(Locale.ROOT);
        OffsetDateTime agora = OffsetDateTime.now(clock);
        Optional<UsuarioCadastroKeycloakExistente> usuarioExistente =
                clienteAdministracaoCadastroKeycloak.buscarUsuarioPorEmail(emailNormalizado);
        String codigoClaro = gerarCodigoNumerico();
        String materialHash = usuarioExistente.map(UsuarioCadastroKeycloakExistente::subjectRemoto)
                .filter(valor -> !valor.isBlank())
                .orElse("email-desconhecido:" + UUID.randomUUID());

        RecuperacaoSenha recuperacaoSenha = recuperacaoSenhaRepositorio.registrar(new RecuperacaoSenha(
                UUID.randomUUID(),
                usuarioExistente.map(UsuarioCadastroKeycloakExistente::subjectRemoto).orElse(null),
                emailNormalizado,
                hashCodigoEmail(codigoClaro, emailNormalizado, materialHash),
                agora,
                agora.plusHours(dispositivoProperties.getCodigo().getExpiracaoHoras()),
                agora,
                agora
        ));

        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
        if (usuarioExistente.isPresent()) {
            canalEnvioCodigoRecuperacaoSenhaEmail.enviar(recuperacaoSenha, codigoClaro);
        }

        return new RecuperacaoSenhaIniciada(recuperacaoSenha.getFluxoId());
    }

    public ConfirmacaoCodigoRecuperacaoSenhaRealizada confirmarCodigo(final UUID fluxoId, final String codigo) {
        RecuperacaoSenha recuperacaoSenha = obterRecuperacao(fluxoId);
        if (recuperacaoSenha.senhaJaRedefinida()) {
            return new ConfirmacaoCodigoRecuperacaoSenhaRealizada(fluxoId, true, false);
        }
        if (recuperacaoSenha.codigoJaConfirmado()) {
            return new ConfirmacaoCodigoRecuperacaoSenhaRealizada(fluxoId, true, true);
        }

        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (recuperacaoSenha.codigoExpirado(agora)) {
            throw falha(Tipo.CODIGO_EXPIRADO, "O código de recuperação expirou.");
        }
        if (recuperacaoSenha.getTentativasConfirmacaoEmail() >= dispositivoProperties.getCodigo().getTentativasMaximas()) {
            throw falha(Tipo.LIMITE_ATINGIDO, "O limite de tentativas de recuperação foi atingido.");
        }

        recuperacaoSenha.registrarTentativaConfirmacao(agora);
        String codigoNormalizado = obrigatorio(codigo, "codigo");
        if (!recuperacaoSenha.possuiDestinoReal()) {
            throw falha(Tipo.DADO_INVALIDO, "O código de recuperação informado é inválido.");
        }
        if (!Objects.equals(
                recuperacaoSenha.getCodigoEmailHash(),
                hashCodigoEmail(
                        codigoNormalizado,
                        recuperacaoSenha.getEmailPrincipal(),
                        recuperacaoSenha.getSubjectRemoto()))) {
            throw falha(Tipo.DADO_INVALIDO, "O código de recuperação informado é inválido.");
        }

        recuperacaoSenha.marcarCodigoConfirmado(agora);
        recuperacaoSenhaRepositorio.atualizar(recuperacaoSenha);
        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
        return new ConfirmacaoCodigoRecuperacaoSenhaRealizada(fluxoId, true, true);
    }

    public void reenviarCodigo(final UUID fluxoId) {
        RecuperacaoSenha recuperacaoSenha = obterRecuperacao(fluxoId);
        if (recuperacaoSenha.senhaJaRedefinida() || recuperacaoSenha.codigoJaConfirmado()) {
            return;
        }
        if (recuperacaoSenha.ultrapassouReenviosEmail(dispositivoProperties.getCodigo().getReenviosMaximos())) {
            throw falha(Tipo.LIMITE_ATINGIDO, "O limite de reenvios foi atingido.");
        }

        OffsetDateTime agora = OffsetDateTime.now(clock);
        String codigoClaro = gerarCodigoNumerico();
        String materialHash = recuperacaoSenha.possuiDestinoReal()
                ? recuperacaoSenha.getSubjectRemoto()
                : "email-desconhecido:" + UUID.randomUUID();
        recuperacaoSenha.atualizarCodigoEmail(
                hashCodigoEmail(codigoClaro, recuperacaoSenha.getEmailPrincipal(), materialHash),
                agora,
                agora.plusHours(dispositivoProperties.getCodigo().getExpiracaoHoras()),
                agora
        );
        recuperacaoSenhaRepositorio.atualizar(recuperacaoSenha);
        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
        if (recuperacaoSenha.possuiDestinoReal()) {
            canalEnvioCodigoRecuperacaoSenhaEmail.enviar(recuperacaoSenha, codigoClaro);
        }
    }

    public void redefinirSenha(final UUID fluxoId, final String senhaPura, final String confirmacaoSenha) {
        RecuperacaoSenha recuperacaoSenha = obterRecuperacao(fluxoId);
        if (!recuperacaoSenha.codigoJaConfirmado()) {
            throw falha(Tipo.CONFLITO, "A recuperação de senha ainda não foi validada por código.");
        }
        if (recuperacaoSenha.senhaJaRedefinida()) {
            return;
        }

        String senha = exigirSenhaObrigatoria(senhaPura, "senha");
        String confirmacao = exigirSenhaObrigatoria(confirmacaoSenha, "confirmacaoSenha");
        if (!Objects.equals(senha, confirmacao)) {
            throw falha(Tipo.DADO_INVALIDO, "A confirmação de senha não confere.");
        }
        validarPoliticaSenha(senha);

        if (!recuperacaoSenha.possuiDestinoReal()) {
            throw falha(Tipo.DADO_INVALIDO, "Não foi possível redefinir a senha informada.");
        }

        clienteAdministracaoCadastroKeycloak.redefinirSenha(recuperacaoSenha.getSubjectRemoto(), senha);
        tokenDispositivoService.revogarTokensAtivos(
                recuperacaoSenha.getSubjectRemoto(),
                MotivoRevogacaoToken.REDEFINICAO_SENHA
        );
        encerrarSessoesAutenticadasSePossivel(recuperacaoSenha.getSubjectRemoto());
        recuperacaoSenha.marcarSenhaRedefinida(OffsetDateTime.now(clock));
        recuperacaoSenhaRepositorio.atualizar(recuperacaoSenha);
        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
    }

    public static void validarPoliticaSenha(final String senhaPura) {
        String senha = exigirSenhaObrigatoria(senhaPura, "senha").trim();
        boolean possuiMaiuscula = senha.chars().anyMatch(Character::isUpperCase);
        boolean possuiMinuscula = senha.chars().anyMatch(Character::isLowerCase);
        boolean possuiNumero = senha.chars().anyMatch(Character::isDigit);
        boolean possuiEspecial = senha.chars().anyMatch(caractere -> !Character.isLetterOrDigit(caractere));
        if (senha.length() < COMPRIMENTO_MINIMO_SENHA
                || !possuiMaiuscula || !possuiMinuscula || !possuiNumero || !possuiEspecial) {
            throw falha(
                    Tipo.DADO_INVALIDO,
                    "A senha deve ter no mínimo 8 caracteres, uma letra maiúscula, uma letra minúscula, um número e um caractere especial."
            );
        }
    }

    private RecuperacaoSenha obterRecuperacao(final UUID fluxoId) {
        if (fluxoId == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "fluxoId é obrigatório.");
        }
        return recuperacaoSenhaRepositorio.buscarPorFluxoId(fluxoId)
                .orElseThrow(() -> falha(Tipo.FLUXO_NAO_ENCONTRADO, "Fluxo de recuperação não encontrado."));
    }

    private String gerarCodigoNumerico() {
        int limite = (int) Math.pow(BASE_DECIMAL, dispositivoProperties.getCodigo().getTamanho());
        String formato = "%0" + dispositivoProperties.getCodigo().getTamanho() + "d";
        return formato.formatted(SECURE_RANDOM.nextInt(limite));
    }

    private String hashCodigoEmail(final String codigoClaro,
                                   final String emailPrincipal,
                                   final String subjectRemoto) {
        String material = obrigatorio(codigoClaro, "codigoClaro")
                + "|" + obrigatorio(emailPrincipal, "emailPrincipal")
                + "|" + obrigatorio(subjectRemoto, "subjectRemoto")
                + "|RECUPERACAO_SENHA";
        try {
            byte[] resultado = hmacSha256.calcularHmacSha256(
                    dispositivoProperties.getCodigo().getSegredoHmac().getBytes(StandardCharsets.UTF_8),
                    material.getBytes(StandardCharsets.UTF_8)
            );
            return hexFormat.formatHex(resultado);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Falha ao calcular o hash do código de recuperação de senha.", ex);
        }
    }

    private static String obrigatorio(final String valor, final String campo) {
        String normalizado = Objects.requireNonNull(valor, campo + " é obrigatório").trim();
        if (normalizado.isBlank()) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, campo + " é obrigatório.");
        }
        return normalizado;
    }

    static String exigirSenhaObrigatoria(final String senha, final String campo) {
        if (senha == null || senha.isBlank()) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, campo + " é obrigatório.");
        }
        return senha;
    }

    private void sincronizarRecuperacaoSeConfigurado(final RecuperacaoSenha recuperacaoSenha) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.sincronizarRecuperacaoSenha(recuperacaoSenha);
        }
    }

    private void encerrarSessoesAutenticadasSePossivel(final String subjectRemoto) {
        try {
            clienteAdministracaoCadastroKeycloak.encerrarSessoesUsuario(subjectRemoto);
        } catch (RuntimeException exception) {
            logAplicacao.registrar(
                    RecuperacaoSenhaService.class,
                    NivelLogAplicacao.AVISO,
                    "Falha ao encerrar sessoes remotas apos redefinicao de senha. tipoErro={}",
                    exception.getClass().getSimpleName()
            );
        }
    }

    private static RecuperacaoSenhaException falha(final Tipo tipo, final String mensagem) {
        return new RecuperacaoSenhaException(tipo, mensagem);
    }
}
