package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import java.util.List;
import java.util.UUID;

/** Define a persistência dos vínculos sociais confirmados durante o cadastro. */
public interface CadastroVinculoSocialConfirmadoPortaSaida {

    void registrar(UUID cadastroId, List<VinculoSocialConfirmadoCadastro> vinculos);

    List<VinculoSocialConfirmadoCadastro> listarAtivos(UUID cadastroId);

    void consumir(UUID cadastroId);
}
