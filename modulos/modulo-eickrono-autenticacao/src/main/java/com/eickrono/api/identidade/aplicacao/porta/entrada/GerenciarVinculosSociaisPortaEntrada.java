package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.comando.AtualizarAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.comando.UploadAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;

/** Reúne os casos de uso autenticados de vínculos sociais e preferência de avatar. */
public interface GerenciarVinculosSociaisPortaEntrada {
    /** @param identidade pessoa autenticada; @param aplicacaoId aplicação opcional; @return vínculos atuais. */
    VinculosSociaisResultado listar(IdentidadeAutenticada identidade, String aplicacaoId);
    /** @param identidade pessoa autenticada; @param provedor alias social; @param credencial identidade validada pelo provedor
     * @param avatarPreferido preferência de avatar; @param aplicacaoId aplicação opcional; @return vínculos atualizados. */
    VinculosSociaisResultado vincularValidado(
            IdentidadeAutenticada identidade,
            String provedor,
            CredencialSocialValidada credencial,
            boolean avatarPreferido,
            String aplicacaoId);
    /** @param identidade pessoa autenticada; @param provedor alias social; @param aplicacaoId aplicação opcional; @return vínculos sincronizados. */
    VinculosSociaisResultado sincronizar(IdentidadeAutenticada identidade, String provedor, String aplicacaoId);
    /** @param identidade pessoa autenticada; @param provedor alias social; @param senha confirmação opcional
     * @param aplicacaoId aplicação opcional; @return vínculos restantes. */
    VinculosSociaisResultado remover(IdentidadeAutenticada identidade, String provedor, String senha, String aplicacaoId);
    /** @param identidade pessoa autenticada; @param comando nova preferência; @return vínculos atualizados. */
    VinculosSociaisResultado atualizarAvatarPreferido(IdentidadeAutenticada identidade,
                                                      AtualizarAvatarPreferidoComando comando);
    /** @param identidade pessoa autenticada; @param comando arquivo de avatar; @return vínculos atualizados. */
    VinculosSociaisResultado uploadAvatarPreferido(IdentidadeAutenticada identidade, UploadAvatarPreferidoComando comando);
}
