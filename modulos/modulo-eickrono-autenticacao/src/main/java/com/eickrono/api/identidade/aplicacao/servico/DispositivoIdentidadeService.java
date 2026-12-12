package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoIdentidadeRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.PessoaRepositorioPortaSaida;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Mantém a identidade explícita do aparelho vinculada à pessoa.
 */
public class DispositivoIdentidadeService {

    private final DispositivoIdentidadeRepositorioPortaSaida dispositivoRepositorio;
    private final Clock clock;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService;

    public DispositivoIdentidadeService(DispositivoIdentidadeRepositorioPortaSaida dispositivoRepositorio,
                                        Clock clock,
                                        SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService) {
        this.dispositivoRepositorio = dispositivoRepositorio;
        this.clock = clock;
        this.sincronizacaoModeloMultiappService = sincronizacaoModeloMultiappService;
    }

    public DispositivoIdentidadeService(final DispositivoIdentidadeRepositorioPortaSaida dispositivoRepositorio,
                                        final Clock clock) {
        this(dispositivoRepositorio, clock, null);
    }

    public DispositivoIdentidadeService(final DispositivoIdentidadeRepositorioPortaSaida dispositivoRepositorio,
                                        final PessoaRepositorioPortaSaida pessoaRepositorio,
                                        final Clock clock) {
        this(dispositivoRepositorio, clock);
    }

    public DispositivoIdentidade garantirDispositivo(String usuarioSub,
                                                     Long pessoaIdPerfil,
                                                     RegistroDispositivo registro) {
        String usuarioSubObrigatorio = Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");
        RegistroDispositivo registroObrigatorio = Objects.requireNonNull(registro, "registro é obrigatório");
        OffsetDateTime agora = OffsetDateTime.now(clock);

        DispositivoIdentidade dispositivo = dispositivoRepositorio
                .findByUsuarioSubAndFingerprint(usuarioSubObrigatorio, registroObrigatorio.getFingerprint())
                .orElseGet(() -> new DispositivoIdentidade(
                        usuarioSubObrigatorio,
                        pessoaIdPerfil,
                        registroObrigatorio.getFingerprint(),
                        registroObrigatorio.getPlataforma(),
                        registroObrigatorio.getVersaoAplicativo().orElse(null),
                        registroObrigatorio.getChavePublica().orElse(null),
                        StatusDispositivoIdentidade.ATIVO,
                        agora,
                        agora));

        dispositivo.atualizarMetadados(
                registroObrigatorio.getPlataforma(),
                registroObrigatorio.getVersaoAplicativo().orElse(null),
                registroObrigatorio.getChavePublica().orElse(null),
                agora);
        dispositivo.atualizarPessoaIdPerfil(pessoaIdPerfil, agora);

        DispositivoIdentidade salvo = dispositivoRepositorio.save(dispositivo);
        sincronizarDispositivoSeConfigurado(salvo);
        return salvo;
    }

    public DispositivoIdentidade garantirDispositivo(final Pessoa pessoa, final RegistroDispositivo registro) {
        Pessoa pessoaObrigatoria = Objects.requireNonNull(pessoa, "pessoa é obrigatória");
        return garantirDispositivo(pessoaObrigatoria.getSub(), pessoaObrigatoria.getId(), registro);
    }

    public DispositivoIdentidade garantirDispositivoParaToken(TokenDispositivo token) {
        TokenDispositivo tokenObrigatorio = Objects.requireNonNull(token, "token é obrigatório");
        return tokenObrigatorio.getDispositivo().orElseGet(() -> {
            return garantirDispositivo(
                    tokenObrigatorio.getRegistro().getUsuarioSub().orElseThrow(
                            () -> new IllegalStateException("Token sem usuarioSub no registro associado.")),
                    tokenObrigatorio.getRegistro().getPessoaIdPerfil().orElse(null),
                    tokenObrigatorio.getRegistro());
        });
    }

    private void sincronizarDispositivoSeConfigurado(final DispositivoIdentidade dispositivo) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.sincronizarDispositivoIdentidade(dispositivo);
        }
    }
}
