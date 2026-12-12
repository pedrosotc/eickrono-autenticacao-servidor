package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoSessaoRegistrado;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.AuditoriaService;
import com.eickrono.api.identidade.aplicacao.servico.DispositivoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoLoginSilenciosoService;
import com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService;
import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoIdentidadeRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.RegistroDispositivoRepositorioPortaSaida;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém a transação do registro silencioso fora da aplicação. */
@Service
public class RegistroDispositivoLoginSilenciosoTransacionalAdaptador
        extends RegistroDispositivoLoginSilenciosoService {

    public RegistroDispositivoLoginSilenciosoTransacionalAdaptador(
            final RegistroDispositivoRepositorioPortaSaida registroDispositivoRepositorio,
            final DispositivoIdentidadeRepositorioPortaSaida dispositivoIdentidadeRepositorio,
            final DispositivoIdentidadeService dispositivoIdentidadeService,
            final TokenDispositivoService tokenDispositivoService,
            final ConfiguracaoDispositivo dispositivoProperties,
            final AuditoriaService auditoriaService,
            final Clock clock,
            final HmacSha256PortaSaida hmacSha256,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService) {
        super(registroDispositivoRepositorio, dispositivoIdentidadeRepositorio, dispositivoIdentidadeService,
                tokenDispositivoService, dispositivoProperties, auditoriaService, clock,
                hmacSha256, sincronizacaoModeloMultiappService);
    }

    @Override
    @Transactional
    public DispositivoSessaoRegistrado registrar(
            final ContextoPessoaPerfilSistema contexto,
            final DispositivoSessaoComando dispositivo) {
        return super.registrar(contexto, dispositivo);
    }
}
