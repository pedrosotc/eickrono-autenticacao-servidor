package com.eickrono.api.identidade.aplicacao.resultado;

import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Representa o registro pendente criado pela aplicação.
 *
 * @param registroId identificador gerado para o registro.
 * @param expiraEm instante limite para confirmar o registro.
 * @param status estado atual do registro.
 * @param canaisConfirmacao canais nos quais foram enviados códigos.
 */
public record RegistroDispositivoResultado(
        UUID registroId,
        OffsetDateTime expiraEm,
        StatusRegistroDispositivo status,
        List<CanalVerificacao> canaisConfirmacao) {

    /**
     * Copia os canais para evitar mutação do resultado após sua criação.
     */
    public RegistroDispositivoResultado {
        canaisConfirmacao = canaisConfirmacao == null ? List.of() : List.copyOf(canaisConfirmacao);
    }
}
