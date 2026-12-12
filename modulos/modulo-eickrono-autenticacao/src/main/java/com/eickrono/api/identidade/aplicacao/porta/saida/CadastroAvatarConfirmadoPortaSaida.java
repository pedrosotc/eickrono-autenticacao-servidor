package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.AvatarCadastroConfirmado;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Define o registro e a associação dos avatares confirmados no cadastro. */
public interface CadastroAvatarConfirmadoPortaSaida {

    void registrar(UUID cadastroId, List<AvatarCadastroConfirmado> avatares);

    void consumirParaUsuario(UUID cadastroId, String subjectRemoto, Long clienteEcossistemaId,
                             OffsetDateTime atualizadoEm);
}
