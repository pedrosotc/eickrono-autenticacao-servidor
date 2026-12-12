package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import java.util.Optional;

/** Localiza a identidade de uma pessoa no projeto atual a partir do e-mail ou login público. */
public interface LocalizadorPerfilSistemaProjetoPorEmailPortaSaida {

    Optional<PerfilSistemaProjetoPorEmailResolvido> localizar(Long clienteEcossistemaId, String emailInformado);

    Optional<PerfilSistemaProjetoPorEmailResolvido> localizarPorIdentificadorPublico(
            Long clienteEcossistemaId,
            String identificadorPublico);
}
