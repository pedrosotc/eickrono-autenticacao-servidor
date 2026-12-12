package com.eickrono.api.identidade.adaptador.saida.sms;

import com.eickrono.api.identidade.aplicacao.servico.FornecedorEnvioSms;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fornecedor de SMS de desenvolvimento que apenas escreve o envio no log.
 */
public class FornecedorEnvioSmsLog implements FornecedorEnvioSms {

    private static final Logger LOGGER = LoggerFactory.getLogger(FornecedorEnvioSmsLog.class);

    @Override
    public String identificador() {
        return "log";
    }

    @Override
    public void enviarSms(RegistroDispositivo registro, String destino, String codigo) {
        LOGGER.info("Entrega de código por SMS simulada pelo provedor de log; valor omitido.");
    }
}
