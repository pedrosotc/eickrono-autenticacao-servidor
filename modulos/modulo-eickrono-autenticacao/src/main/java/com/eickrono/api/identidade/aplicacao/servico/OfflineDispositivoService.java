package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.comando.EventoOfflineDispositivoComando;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException.Tipo;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.resultado.PoliticaOfflineDispositivoResultado;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.EventoOfflineDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.EventoOfflineDispositivoRepositorioPortaSaida;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Publica a politica offline do backend e registra a reconciliacao de eventos offline.
 */
public class OfflineDispositivoService {

    private final ConfiguracaoDispositivo dispositivoProperties;
    private final TokenDispositivoService tokenDispositivoService;
    private final DispositivoIdentidadeService dispositivoIdentidadeService;
    private final EventoOfflineDispositivoRepositorioPortaSaida eventoOfflineRepositorio;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    public OfflineDispositivoService(ConfiguracaoDispositivo dispositivoProperties,
                                     TokenDispositivoService tokenDispositivoService,
                                     DispositivoIdentidadeService dispositivoIdentidadeService,
                                     EventoOfflineDispositivoRepositorioPortaSaida eventoOfflineRepositorio,
                                     AuditoriaService auditoriaService,
                                     Clock clock) {
        this.dispositivoProperties = dispositivoProperties;
        this.tokenDispositivoService = tokenDispositivoService;
        this.dispositivoIdentidadeService = dispositivoIdentidadeService;
        this.eventoOfflineRepositorio = eventoOfflineRepositorio;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    public PoliticaOfflineDispositivoResultado obterPolitica() {
        ConfiguracaoDispositivo.Offline offline = dispositivoProperties.getOffline();
        List<String> condicoes = new ArrayList<>();
        if (offline.isBloquearQuandoTokenRevogado()) {
            condicoes.add("TOKEN_REVOGADO");
        }
        if (offline.isBloquearQuandoTokenExpirado()) {
            condicoes.add("TOKEN_EXPIRADO");
        }
        if (offline.isBloquearQuandoDispositivoSemConfianca()) {
            condicoes.add("DISPOSITIVO_SEM_CONFIANCA");
        }
        return new PoliticaOfflineDispositivoResultado(
                offline.isPermitido(),
                offline.getTempoMaximoMinutos(),
                offline.isExigeReconciliacao(),
                List.copyOf(condicoes),
                listarEventosPermitidos());
    }

    public void registrarEventosOffline(String usuarioSub,
                                        String tokenDispositivo,
                                        List<EventoOfflineDispositivoComando> eventosInformados) {
        Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");
        Objects.requireNonNull(tokenDispositivo, "tokenDispositivo é obrigatório");
        if (!dispositivoProperties.getOffline().isPermitido()) {
            throw new RegistroDispositivoException(
                    Tipo.USO_OFFLINE_DESABILITADO,
                    "Uso offline desabilitado pela politica do servidor");
        }

        List<EventoOfflineDispositivoComando> eventos = Objects.requireNonNull(
                eventosInformados,
                "eventosInformados é obrigatório"
        );
        if (eventos.isEmpty()) {
            throw new RegistroDispositivoException(Tipo.SOLICITACAO_INVALIDA, "Nenhum evento offline informado");
        }

        TokenDispositivo token = tokenDispositivoService.validarTokenAtivo(usuarioSub, tokenDispositivo)
                .orElseThrow(() -> new RegistroDispositivoException(Tipo.RECONCILIACAO_OFFLINE_BLOQUEADA,
                        "Token de dispositivo inválido para reconciliação offline"));
        DispositivoIdentidade dispositivo = dispositivoIdentidadeService.garantirDispositivoParaToken(token);

        if (!dispositivo.estaConfiavel() && dispositivoProperties.getOffline().isBloquearQuandoDispositivoSemConfianca()) {
            throw new RegistroDispositivoException(
                    Tipo.RECONCILIACAO_OFFLINE_BLOQUEADA,
                    "Dispositivo sem confiança para reconciliação offline");
        }

        OffsetDateTime registradoEm = OffsetDateTime.now(clock);
        Set<TipoEventoOfflineDispositivo> eventosPermitidos = tiposEventosPermitidos();
        for (EventoOfflineDispositivoComando eventoRequest : eventos) {
            if (eventoRequest == null || eventoRequest.tipoEvento() == null) {
                throw new RegistroDispositivoException(Tipo.SOLICITACAO_INVALIDA, "Evento offline inválido");
            }
            if (!eventosPermitidos.contains(eventoRequest.tipoEvento())) {
                throw new RegistroDispositivoException(
                        Tipo.SOLICITACAO_INVALIDA,
                        "Tipo de evento offline nao permitido pela politica do servidor");
            }
            OffsetDateTime ocorridoEm = Objects.requireNonNullElse(eventoRequest.ocorridoEm(), registradoEm);
            EventoOfflineDispositivo evento = new EventoOfflineDispositivo(
                    UUID.randomUUID(),
                    dispositivo,
                    token,
                    Objects.requireNonNull(eventoRequest.tipoEvento()),
                    eventoRequest.detalhes(),
                    ocorridoEm,
                    registradoEm);
            eventoOfflineRepositorio.registrar(evento);
        }

        auditoriaService.registrarEvento(
                "DISPOSITIVO_EVENTOS_OFFLINE_REGISTRADOS",
                usuarioSub,
                "Eventos offline reconciliados: " + eventos.size());
    }

    private List<String> listarEventosPermitidos() {
        return tiposEventosPermitidos().stream()
                .map(Enum::name)
                .sorted()
                .toList();
    }

    private Set<TipoEventoOfflineDispositivo> tiposEventosPermitidos() {
        return dispositivoProperties.getOffline().getEventosPermitidos().stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .map(valor -> {
                    try {
                        return TipoEventoOfflineDispositivo.valueOf(valor.toUpperCase(Locale.ROOT));
                    } catch (IllegalArgumentException ex) {
                        throw new IllegalStateException(
                                "Evento offline configurado invalido: " + valor,
                                ex
                        );
                    }
                })
                .collect(Collectors.toUnmodifiableSet());
    }
}
