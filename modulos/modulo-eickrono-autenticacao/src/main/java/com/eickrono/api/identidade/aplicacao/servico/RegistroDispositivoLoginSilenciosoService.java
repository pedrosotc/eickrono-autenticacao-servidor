package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoSessaoRegistrado;
import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoIdentidadeRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.RegistroDispositivoRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class RegistroDispositivoLoginSilenciosoService {

    private final RegistroDispositivoRepositorioPortaSaida registroDispositivoRepositorio;
    private final DispositivoIdentidadeRepositorioPortaSaida dispositivoIdentidadeRepositorio;
    private final DispositivoIdentidadeService dispositivoIdentidadeService;
    private final TokenDispositivoService tokenDispositivoService;
    private final ConfiguracaoDispositivo dispositivoProperties;
    private final AuditoriaService auditoriaService;
    private final Clock clock;
    private final HmacSha256PortaSaida hmacSha256;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService;

    public RegistroDispositivoLoginSilenciosoService(
            final RegistroDispositivoRepositorioPortaSaida registroDispositivoRepositorio,
            final DispositivoIdentidadeRepositorioPortaSaida dispositivoIdentidadeRepositorio,
            final DispositivoIdentidadeService dispositivoIdentidadeService,
            final TokenDispositivoService tokenDispositivoService,
            final ConfiguracaoDispositivo dispositivoProperties,
            final AuditoriaService auditoriaService,
            final Clock clock,
            final HmacSha256PortaSaida hmacSha256,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService) {
        this.registroDispositivoRepositorio = Objects.requireNonNull(
                registroDispositivoRepositorio, "registroDispositivoRepositorio é obrigatório");
        this.dispositivoIdentidadeRepositorio = Objects.requireNonNull(
                dispositivoIdentidadeRepositorio, "dispositivoIdentidadeRepositorio é obrigatório");
        this.dispositivoIdentidadeService = Objects.requireNonNull(
                dispositivoIdentidadeService, "dispositivoIdentidadeService é obrigatório");
        this.tokenDispositivoService = Objects.requireNonNull(
                tokenDispositivoService, "tokenDispositivoService é obrigatório");
        this.dispositivoProperties = Objects.requireNonNull(
                dispositivoProperties, "dispositivoProperties é obrigatório");
        this.auditoriaService = Objects.requireNonNull(auditoriaService, "auditoriaService é obrigatório");
        this.clock = Objects.requireNonNull(clock, "clock é obrigatório");
        this.hmacSha256 = Objects.requireNonNull(hmacSha256, "hmacSha256 é obrigatório");
        this.sincronizacaoModeloMultiappService = sincronizacaoModeloMultiappService;
    }

    public RegistroDispositivoLoginSilenciosoService(
            final RegistroDispositivoRepositorioPortaSaida registroDispositivoRepositorio,
            final DispositivoIdentidadeRepositorioPortaSaida dispositivoIdentidadeRepositorio,
            final DispositivoIdentidadeService dispositivoIdentidadeService,
            final TokenDispositivoService tokenDispositivoService,
            final ConfiguracaoDispositivo dispositivoProperties,
            final AuditoriaService auditoriaService,
            final Clock clock,
            final HmacSha256PortaSaida hmacSha256) {
        this(
                registroDispositivoRepositorio,
                dispositivoIdentidadeRepositorio,
                dispositivoIdentidadeService,
                tokenDispositivoService,
                dispositivoProperties,
                auditoriaService,
                clock,
                hmacSha256,
                null
        );
    }

    public DispositivoSessaoRegistrado registrar(final ContextoPessoaPerfilSistema contexto,
                                                 final DispositivoSessaoComando dispositivo) {
        ContextoPessoaPerfilSistema contextoObrigatorio = Objects.requireNonNull(contexto, "contexto é obrigatório");
        DispositivoSessaoComando dispositivoObrigatorio = Objects.requireNonNull(
                dispositivo, "dispositivo é obrigatório");
        OffsetDateTime agora = OffsetDateTime.now(clock);
        String fingerprint = derivarFingerprint(dispositivoObrigatorio);
        String plataforma = normalizarObrigatorio(dispositivoObrigatorio.plataforma(), "plataforma").toUpperCase(Locale.ROOT);
        String versaoApp = normalizarOpcional(dispositivoObrigatorio.versaoApp());

        dispositivoIdentidadeRepositorio.findByUsuarioSubAndFingerprint(contextoObrigatorio.sub(), fingerprint)
                .ifPresent(this::validarEstadoDispositivoParaLogin);

        RegistroDispositivo registro = new RegistroDispositivo(
                UUID.randomUUID(),
                contextoObrigatorio.sub(),
                contextoObrigatorio.pessoaId(),
                contextoObrigatorio.emailPrincipal(),
                null,
                fingerprint,
                plataforma,
                versaoApp,
                null,
                StatusRegistroDispositivo.CONFIRMADO,
                agora,
                agora.plusHours(dispositivoProperties.getToken().getValidadeHoras())
        );
        registro.definirStatus(StatusRegistroDispositivo.CONFIRMADO, agora);
        registroDispositivoRepositorio.save(registro);
        sincronizarRegistroSeConfigurado(registro);

        DispositivoIdentidade dispositivoIdentidade = dispositivoIdentidadeService.garantirDispositivo(
                contextoObrigatorio.sub(),
                contextoObrigatorio.pessoaId(),
                registro
        );
        validarEstadoDispositivoParaLogin(dispositivoIdentidade);

        TokenDispositivoService.TokenEmitido tokenEmitido = tokenDispositivoService.emitirToken(
                registro,
                dispositivoIdentidade,
                contextoObrigatorio.sub()
        );

        auditoriaService.registrarEvento(
                "DISPOSITIVO_REGISTRO_SILENCIOSO_LOGIN",
                contextoObrigatorio.sub(),
                "Dispositivo atualizado silenciosamente durante o login"
        );

        return new DispositivoSessaoRegistrado(
                tokenEmitido.tokenClaro(),
                tokenEmitido.entidade().getExpiraEm()
        );
    }

    private void validarEstadoDispositivoParaLogin(final DispositivoIdentidade dispositivo) {
        if (dispositivo.getStatus() == StatusDispositivoIdentidade.ATIVO) {
            return;
        }
        throw new RegistroDispositivoException(
                RegistroDispositivoException.Tipo.DISPOSITIVO_NAO_LIBERADO,
                "Este dispositivo não está liberado para uso com a conta."
        );
    }

    private String derivarFingerprint(final DispositivoSessaoComando dispositivo) {
        return FingerprintDispositivoUtil.derivar(dispositivo, dispositivoProperties, hmacSha256);
    }

    private String normalizarObrigatorio(final String valor, final String campo) {
        String normalizado = normalizarOpcional(valor);
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
        return normalizado;
    }

    private String normalizarOpcional(final String valor) {
        return valor == null ? "" : valor.trim();
    }

    private void sincronizarRegistroSeConfigurado(final RegistroDispositivo registro) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.sincronizarRegistroDispositivo(registro);
        }
    }
}
