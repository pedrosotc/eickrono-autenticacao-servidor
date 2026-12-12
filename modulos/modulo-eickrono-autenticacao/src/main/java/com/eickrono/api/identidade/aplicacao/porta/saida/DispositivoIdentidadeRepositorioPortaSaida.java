package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import java.util.Optional;

public interface DispositivoIdentidadeRepositorioPortaSaida {

    Optional<DispositivoIdentidade> findByUsuarioSubAndFingerprint(String usuarioSub, String fingerprint);

    DispositivoIdentidade save(DispositivoIdentidade dispositivo);
}
