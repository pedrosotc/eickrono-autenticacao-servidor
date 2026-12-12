package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;

import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarRegistroDispositivoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException.Tipo;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.comando.ConfirmarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.aplicacao.comando.ReenviarCodigosDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.SolicitarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ConfirmacaoRegistroDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.RegistroDispositivoResultado;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusCodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;

import com.eickrono.api.identidade.aplicacao.porta.saida.CodigoVerificacaoRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.RegistroDispositivoRepositorioPortaSaida;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Orquestra o ciclo de vida do registro e confirmacao de dispositivos moveis.
 */
public class RegistroDispositivoService implements GerenciarRegistroDispositivoPortaEntrada {

    private static final int BASE_DECIMAL = 10;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RegistroDispositivoRepositorioPortaSaida registroRepositorio;
    private final CodigoVerificacaoRepositorioPortaSaida codigoRepositorio;
    private final TokenDispositivoService tokenDispositivoService;
    private final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService;
    private final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema;
    private final DispositivoIdentidadeService dispositivoIdentidadeService;
    private final ConfiguracaoDispositivo propriedades;
    private final AuditoriaService auditoriaService;
    private final Map<CanalVerificacao, CanalEnvioCodigo> canaisEnvio;
    private final Clock clock;
    private final HmacSha256PortaSaida hmacSha256;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService;
    private final LogAplicacaoPortaSaida registroDispositivoLog;
    private final HexFormat hexFormat = HexFormat.of();

    public RegistroDispositivoService(RegistroDispositivoRepositorioPortaSaida registroRepositorio,
                                      CodigoVerificacaoRepositorioPortaSaida codigoRepositorio,
                                      TokenDispositivoService tokenDispositivoService,
                                      ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService,
                                      DispositivoIdentidadeService dispositivoIdentidadeService,
                                      ConfiguracaoDispositivo propriedades,
                                      AuditoriaService auditoriaService,
                                      List<CanalEnvioCodigo> canaisEnvio,
                                      Clock clock,
                                      HmacSha256PortaSaida hmacSha256,
                                      SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
                                      LogAplicacaoPortaSaida registroDispositivoLog) {
        this(
                registroRepositorio,
                codigoRepositorio,
                tokenDispositivoService,
                resolvedorContextoAutenticacaoService,
                null,
                dispositivoIdentidadeService,
                propriedades,
                auditoriaService,
                canaisEnvio,
                clock,
                hmacSha256,
                sincronizacaoModeloMultiappService,
                registroDispositivoLog
        );
    }

    RegistroDispositivoService(final RegistroDispositivoRepositorioPortaSaida registroRepositorio,
                               final CodigoVerificacaoRepositorioPortaSaida codigoRepositorio,
                               final TokenDispositivoService tokenDispositivoService,
                               final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService,
                               final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                               final DispositivoIdentidadeService dispositivoIdentidadeService,
                               final ConfiguracaoDispositivo propriedades,
                               final AuditoriaService auditoriaService,
                               final List<CanalEnvioCodigo> canaisEnvio,
                               final Clock clock,
                               final HmacSha256PortaSaida hmacSha256,
                               final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
                               final LogAplicacaoPortaSaida registroDispositivoLog) {
        this.registroRepositorio = registroRepositorio;
        this.codigoRepositorio = codigoRepositorio;
        this.tokenDispositivoService = tokenDispositivoService;
        this.resolvedorContextoAutenticacaoService = resolvedorContextoAutenticacaoService;
        this.clienteContextoPessoaPerfilSistema = clienteContextoPessoaPerfilSistema;
        this.dispositivoIdentidadeService = dispositivoIdentidadeService;
        this.propriedades = propriedades;
        this.auditoriaService = auditoriaService;
        this.canaisEnvio = construirMapaCanais(canaisEnvio);
        this.clock = clock;
        this.hmacSha256 = Objects.requireNonNull(hmacSha256, "hmacSha256 é obrigatório");
        this.sincronizacaoModeloMultiappService = sincronizacaoModeloMultiappService;
        this.registroDispositivoLog = registroDispositivoLog;
    }

    @Override
    public RegistroDispositivoResultado solicitarRegistroParaSessao(final ContextoPessoaPerfilSistema contexto,
                                                                     final DispositivoSessaoComando dispositivo) {
        ContextoPessoaPerfilSistema contextoObrigatorio = Objects.requireNonNull(contexto, "contexto é obrigatório");
        DispositivoSessaoComando dispositivoObrigatorio = Objects.requireNonNull(
                dispositivo, "dispositivo é obrigatório");
        return solicitarRegistro(new SolicitarRegistroDispositivoComando(
                normalizarObrigatorio(contextoObrigatorio.emailPrincipal(), "emailPrincipal"),
                null,
                FingerprintDispositivoUtil.derivar(dispositivoObrigatorio, propriedades, hmacSha256),
                normalizarObrigatorio(dispositivoObrigatorio.plataforma(), "plataforma"),
                normalizarObrigatorio(dispositivoObrigatorio.versaoApp(), "versaoApp"),
                null), Optional.of(contextoObrigatorio.sub()));
    }

    @Override
    public RegistroDispositivoResultado solicitarRegistro(final SolicitarRegistroDispositivoComando request,
                                                          final Optional<String> usuarioSubOpt) {
        SolicitarRegistroDispositivoComando comando = Objects.requireNonNull(request, "request é obrigatório");
        OffsetDateTime agora = OffsetDateTime.now(clock);
        OffsetDateTime expiraEm = agora.plusHours(propriedades.getCodigo().getExpiracaoHoras());
        UUID id = UUID.randomUUID();
        String emailNormalizado = normalizarObrigatorio(comando.email(), "email").toLowerCase(Locale.ROOT);
        String usuarioSub = usuarioSubOpt.orElse(null);
        Long pessoaIdPerfil = resolverContextoPessoa(usuarioSub, emailNormalizado)
                .map(ContextoPessoaPerfilSistema::pessoaId)
                .orElse(null);
        String telefoneNormalizado = normalizarTelefone(comando.telefone());
        RegistroDispositivo registro = new RegistroDispositivo(
                id,
                usuarioSub,
                pessoaIdPerfil,
                emailNormalizado,
                telefoneNormalizado,
                normalizarObrigatorio(comando.fingerprint(), "fingerprint"),
                normalizarObrigatorio(comando.plataforma(), "plataforma"),
                normalizarObrigatorio(comando.versaoAplicativo(), "versaoAplicativo"),
                comando.chavePublica(),
                StatusRegistroDispositivo.PENDENTE,
                agora,
                expiraEm
        );

        List<CodigoGerado> codigosGerados = new ArrayList<>();
        codigosGerados.add(gerarCodigo(registro, CanalVerificacao.EMAIL, emailNormalizado, agora, expiraEm));
        if (smsHabilitado() && temTexto(telefoneNormalizado)) {
            codigosGerados.add(gerarCodigo(
                    registro,
                    CanalVerificacao.SMS,
                    Objects.requireNonNull(telefoneNormalizado),
                    agora,
                    expiraEm));
        }
        codigosGerados.forEach(codigo -> registro.adicionarCodigo(codigo.entidade()));

        registroRepositorio.save(registro);
        sincronizarRegistroSeConfigurado(registro);

        codigosGerados.forEach(this::enviarCodigo);

        auditoriaService.registrarEvento("DISPOSITIVO_REGISTRO_SOLICITADO",
                usuarioSubOpt.orElse(emailNormalizado),
                "Registro de dispositivo iniciado");
        registroDispositivoLog.registrar(
                RegistroDispositivoService.class,
                NivelLogAplicacao.INFO,
                "Registro de dispositivo criado. canais={}",
                codigosGerados.stream().map(codigo -> codigo.entidade().getCanal()).toList());

        return new RegistroDispositivoResultado(
                id,
                expiraEm,
                StatusRegistroDispositivo.PENDENTE,
                codigosGerados.stream().map(codigo -> codigo.entidade().getCanal()).toList());
    }

    @Override
    public ConfirmacaoRegistroDispositivoResultado confirmarRegistro(final UUID id,
                                                                     final ConfirmarRegistroDispositivoComando request,
                                                                     final Optional<String> usuarioSubOpt) {
        if (id == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "Id do registro obrigatorio.");
        }
        RegistroDispositivo registro = registroRepositorio.findById(id)
                .orElseThrow(() -> falha(Tipo.REGISTRO_NAO_ENCONTRADO, "Registro não encontrado"));
        OffsetDateTime agora = OffsetDateTime.now(clock);

        if (registro.getStatus() != StatusRegistroDispositivo.PENDENTE) {
            throw falha(Tipo.REGISTRO_EM_CONFLITO, "Registro não está pendente");
        }
        if (registro.getExpiraEm().isBefore(agora)) {
            registro.definirStatus(StatusRegistroDispositivo.EXPIRADO, agora);
            sincronizarRegistroSeConfigurado(registro);
            throw falha(Tipo.REGISTRO_EXPIRADO, "Registro expirado");
        }

        CodigoVerificacao codigoEmail = registro.codigoPorCanal(CanalVerificacao.EMAIL)
                .orElseThrow(() -> falha(Tipo.FALHA_INTERNA, "Código e-mail ausente"));

        try {
            validarCodigo(codigoEmail, request.codigoEmail(), agora);
            registro.codigoPorCanal(CanalVerificacao.SMS)
                    .ifPresent(codigoSms -> validarCodigo(codigoSms, request.codigoSms(), agora));
        } catch (RegistroDispositivoException ex) {
            sincronizarRegistroSeConfigurado(registro);
            throw ex;
        }

        String usuarioSub = resolverUsuarioSub(registro, usuarioSubOpt);
        Long pessoaIdPerfil = registro.getPessoaIdPerfil()
                .or(() -> resolverContextoPessoa(usuarioSub, registro.getEmail()).map(ContextoPessoaPerfilSistema::pessoaId))
                .orElse(null);
        registro.definirUsuarioSub(usuarioSub);
        registro.definirPessoaIdPerfil(pessoaIdPerfil);
        registro.definirStatus(StatusRegistroDispositivo.CONFIRMADO, agora);
        registroRepositorio.save(registro);
        DispositivoIdentidade dispositivo = dispositivoIdentidadeService.garantirDispositivo(usuarioSub, pessoaIdPerfil, registro);

        ConfirmacaoRegistroDispositivoResultado response = emitirToken(registro, dispositivo, usuarioSub);
        sincronizarRegistroSeConfigurado(registro);

        auditoriaService.registrarEvento("DISPOSITIVO_VERIFICACAO_SUCESSO",
                usuarioSub,
                "Registro de dispositivo confirmado");
        registroDispositivoLog.registrar(
                RegistroDispositivoService.class,
                NivelLogAplicacao.INFO,
                "Registro de dispositivo confirmado.");

        return response;
    }

    @Override
    public void reenviarCodigos(final UUID id, final ReenviarCodigosDispositivoComando request) {
        if (id == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "Id do registro obrigatorio.");
        }
        RegistroDispositivo registro = registroRepositorio.findById(id)
                .orElseThrow(() -> falha(Tipo.REGISTRO_NAO_ENCONTRADO, "Registro não encontrado"));
        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (registro.getStatus() != StatusRegistroDispositivo.PENDENTE) {
            throw falha(Tipo.REGISTRO_EM_CONFLITO, "Registro não está pendente");
        }
        if (registro.getExpiraEm().isBefore(agora)) {
            registro.definirStatus(StatusRegistroDispositivo.EXPIRADO, agora);
            sincronizarRegistroSeConfigurado(registro);
            throw falha(Tipo.REGISTRO_EXPIRADO, "Registro expirado");
        }

        boolean reenviou = false;
        if (smsHabilitado() && request.deveReenviarSms()) {
            reenviou |= registro.getTelefone()
                    .map(telefone -> reenviarCodigo(registro, CanalVerificacao.SMS, telefone, agora))
                    .orElse(false);
        }
        if (request.deveReenviarEmail()) {
            reenviou |= reenviarCodigo(registro, CanalVerificacao.EMAIL, registro.getEmail(), agora);
        }

        if (!reenviou) {
            throw falha(Tipo.LIMITE_REENVIO_ATINGIDO, "Limite de reenvios atingido");
        }

        registro.incrementarReenvios();
        registroRepositorio.save(registro);
        sincronizarRegistroSeConfigurado(registro);

        auditoriaService.registrarEvento("DISPOSITIVO_CODIGO_REENVIADO",
                registro.getUsuarioSub().orElse(registro.getEmail()),
                "Reenvio de código solicitado");
    }

    @Override
    public void expirarRegistrosPendentes() {
        OffsetDateTime agora = OffsetDateTime.now(clock);
        List<RegistroDispositivo> expirados = registroRepositorio.findByStatusInAndExpiraEmBefore(
                List.of(StatusRegistroDispositivo.PENDENTE),
                agora
        );
        for (RegistroDispositivo registro : expirados) {
            registro.definirStatus(StatusRegistroDispositivo.EXPIRADO, agora);
            registro.getCodigos().forEach(codigo -> codigo.marcarComoExpirado());
            registroRepositorio.save(registro);
            sincronizarRegistroSeConfigurado(registro);
            auditoriaService.registrarEvento("DISPOSITIVO_REGISTRO_EXPIRADO",
                    registro.getUsuarioSub().orElse(registro.getEmail()),
                    "Registro expirado pelo scheduler");
            registroDispositivoLog.registrar(
                RegistroDispositivoService.class,
                    NivelLogAplicacao.INFO,
                    "Registro de dispositivo expirado automaticamente.");
        }
    }

    @Override
    public void revogarToken(String usuarioSub, String token, MotivoRevogacaoToken motivo) {
        Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");
        Objects.requireNonNull(token, "token é obrigatório");
        tokenDispositivoService.validarTokenAtivo(usuarioSub, token)
                .ifPresentOrElse(entidade -> {
                    tokenDispositivoService.revogarToken(entidade, motivo);
                    auditoriaService.registrarEvento("DISPOSITIVO_TOKEN_REVOGADO",
                            usuarioSub,
                            "Token revogado pelo cliente");
                }, () -> registroDispositivoLog.registrar(
                RegistroDispositivoService.class,
                        NivelLogAplicacao.AVISO,
                        "Tentativa de revogar token inexistente."));
    }

    private ConfirmacaoRegistroDispositivoResultado emitirToken(RegistroDispositivo registro,
                                                                DispositivoIdentidade dispositivo,
                                                                String usuarioSub) {
        TokenDispositivoService.TokenEmitido tokenEmitido = tokenDispositivoService.emitirToken(registro, dispositivo, usuarioSub);
        return new ConfirmacaoRegistroDispositivoResultado(
                tokenEmitido.tokenClaro(),
                tokenEmitido.entidade().getExpiraEm(),
                registro.getId(),
                tokenEmitido.entidade().getEmitidoEm()
        );
    }

    private void validarCodigo(CodigoVerificacao codigo, String codigoInformado, OffsetDateTime agora) {
        if (!temTexto(codigoInformado)) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "Código em branco");
        }
        if (codigo.expirado(agora)) {
            codigo.marcarComoExpirado();
            throw falha(Tipo.REGISTRO_EXPIRADO, "Código expirado");
        }
        if (codigo.getStatus() == StatusCodigoVerificacao.BLOQUEADO) {
            throw falha(Tipo.CODIGO_BLOQUEADO, "Código bloqueado por tentativas excedidas");
        }
        if (!Objects.equals(codigo.getCodigoHash(), gerarHashCodigo(codigo.getRegistro().getId(), codigo.getCanal(), codigoInformado))) {
            codigo.registrarTentativaInvalida();
            if (codigo.getStatus() == StatusCodigoVerificacao.BLOQUEADO) {
                codigo.getRegistro().definirStatus(StatusRegistroDispositivo.BLOQUEADO, agora);
            }
            throw falha(Tipo.CODIGO_INVALIDO, "Código inválido");
        }
        codigo.marcarComoConfirmado(agora);
    }

    private boolean reenviarCodigo(RegistroDispositivo registro, CanalVerificacao canal, String destino, OffsetDateTime agora) {
        CodigoVerificacao codigo = registro.codigoPorCanal(canal)
                .orElseThrow(() -> falha(Tipo.FALHA_INTERNA, "Código não encontrado"));
        if (codigo.ultrapassouReenvios()) {
            return false;
        }
        OffsetDateTime novaExpiracao = agora.plusHours(propriedades.getCodigo().getExpiracaoHoras());
        CodigoGerado novoCodigo = gerarCodigo(registro, canal, destino, agora, novaExpiracao);
        codigo.atualizarCodigo(novoCodigo.entidade().getCodigoHash(), agora, novaExpiracao);
        codigoRepositorio.save(codigo);
        enviarCodigo(new CodigoGerado(codigo, novoCodigo.codigoClaro()));
        return true;
    }

    private CodigoGerado gerarCodigo(RegistroDispositivo registro,
                                     CanalVerificacao canal,
                                     String destino,
                                     OffsetDateTime agora,
                                     OffsetDateTime expiraEm) {
        int tamanho = propriedades.getCodigo().getTamanho();
        String codigoClaro = gerarCodigoAleatorio(tamanho);
        String hash = gerarHashCodigo(registro.getId(), canal, codigoClaro);
        CodigoVerificacao entidade = new CodigoVerificacao(
                UUID.randomUUID(),
                canal,
                destino,
                hash,
                propriedades.getCodigo().getTentativasMaximas(),
                propriedades.getCodigo().getReenviosMaximos(),
                StatusCodigoVerificacao.PENDENTE,
                agora,
                expiraEm
        );
        return new CodigoGerado(entidade, codigoClaro);
    }

    private String gerarCodigoAleatorio(int tamanho) {
        StringBuilder builder = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) {
            builder.append(SECURE_RANDOM.nextInt(BASE_DECIMAL));
        }
        return builder.toString();
    }

    private void enviarCodigo(CodigoGerado codigoGerado) {
        CanalEnvioCodigo canalEnvio = canaisEnvio.get(codigoGerado.entidade().getCanal());
        if (canalEnvio == null) {
            throw falha(
                    Tipo.FALHA_INTERNA,
                    "Canal de envio não configurado: " + codigoGerado.entidade().getCanal());
        }
        canalEnvio.enviar(codigoGerado.entidade().getRegistro(), codigoGerado.entidade().getDestino(), codigoGerado.codigoClaro());
    }

    private String gerarHashCodigo(UUID registroId, CanalVerificacao canal, String codigoClaro) {
        String segredo = propriedades.getCodigo().getSegredoHmac();
        if (!temTexto(segredo)) {
            throw new IllegalStateException("identidade.dispositivo.codigo.segredo-hmac deve ser configurado");
        }
        try {
            String chave = segredo + ":" + registroId + ":" + canal.name();
            byte[] resultado = hmacSha256.calcularHmacSha256(
                    chave.getBytes(StandardCharsets.UTF_8),
                    codigoClaro.getBytes(StandardCharsets.UTF_8)
            );
            return hexFormat.formatHex(resultado);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao gerar hash do código de verificação", e);
        }
    }

    private Map<CanalVerificacao, CanalEnvioCodigo> construirMapaCanais(List<CanalEnvioCodigo> canais) {
        Map<CanalVerificacao, CanalEnvioCodigo> mapa = new EnumMap<>(CanalVerificacao.class);
        for (CanalEnvioCodigo canalEnvio : canais) {
            mapa.put(canalEnvio.canal(), canalEnvio);
        }
        return mapa;
    }

    private String resolverUsuarioSub(final RegistroDispositivo registro, final Optional<String> usuarioSubOpt) {
        if (usuarioSubOpt.isPresent()) {
            return usuarioSubOpt.orElseThrow();
        }
        return registro.getUsuarioSub()
                .orElseThrow(() -> falha(
                        Tipo.SOLICITACAO_INVALIDA,
                        "Usuario não identificado para o dispositivo confirmado"));
    }

    private Optional<ContextoPessoaPerfilSistema> resolverContextoPessoa(final String usuarioSub, final String email) {
        if (resolvedorContextoAutenticacaoService != null) {
            return resolvedorContextoAutenticacaoService.buscarPorSubOuEmailPublico(usuarioSub, email);
        }
        Optional<ContextoPessoaPerfilSistema> porSub = temTexto(usuarioSub)
                ? clienteContextoPessoaPerfilSistema.buscarPorSub(usuarioSub)
                : Optional.empty();
        if (porSub.isPresent()) {
            return porSub;
        }
        return temTexto(email)
                ? clienteContextoPessoaPerfilSistema.buscarPorEmail(email)
                : Optional.empty();
    }

    private String normalizarObrigatorio(String valor, String campo) {
        if (!temTexto(valor)) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "Campo obrigatório ausente: " + campo);
        }
        return valor.trim();
    }

    private String normalizarTelefone(String telefone) {
        if (!temTexto(telefone)) {
            return null;
        }
        return telefone.trim();
    }

    private boolean smsHabilitado() {
        return propriedades.getOnboarding().isSmsHabilitado();
    }

    private boolean temTexto(final String valor) {
        return valor != null && !valor.isBlank();
    }

    private RegistroDispositivoException falha(final Tipo tipo, final String mensagem) {
        return new RegistroDispositivoException(tipo, mensagem);
    }

    private record CodigoGerado(CodigoVerificacao entidade, String codigoClaro) {
    }

    private void sincronizarRegistroSeConfigurado(final RegistroDispositivo registro) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.sincronizarRegistroDispositivo(registro);
        }
    }

}
