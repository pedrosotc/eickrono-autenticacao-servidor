package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.OffsetDateTime;
import java.util.List;

/** Define as operações de avatar social e preferido exigidas pela aplicação. */
public interface AvatarSocialProjetoPortaSaida {

    void sincronizar(String subRemoto, String emailPrincipal, Long clienteEcossistemaId,
                     OffsetDateTime criadoEm, OffsetDateTime atualizadoEm,
                     List<IdentidadeFederadaKeycloak> identidadesFederadas);

    void sincronizar(String subRemoto, String emailPrincipal, Long clienteEcossistemaId,
                     OffsetDateTime criadoEm, OffsetDateTime atualizadoEm,
                     String identificadorPublicoCliente,
                     List<IdentidadeFederadaKeycloak> identidadesFederadas);

    PreferenciaAvatarProjeto buscarPreferencia(String subRemoto, Long clienteEcossistemaId);

    void definirAvatarSocial(String subRemoto, Long clienteEcossistemaId,
                             ProvedorVinculoSocial provedor, OffsetDateTime atualizadoEm);

    void definirAvatarUrl(String subRemoto, Long clienteEcossistemaId,
                          String url, OffsetDateTime atualizadoEm);

    void limparAvatarPreferido(String subRemoto, Long clienteEcossistemaId, OffsetDateTime atualizadoEm);
}
