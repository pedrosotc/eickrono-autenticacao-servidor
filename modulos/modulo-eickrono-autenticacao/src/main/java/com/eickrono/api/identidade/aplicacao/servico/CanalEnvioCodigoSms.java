package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.excecao.FornecedorEnvioSmsNaoConfiguradoException;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Canal de envio SMS que delega para o fornecedor configurado por política.
 */
public final class CanalEnvioCodigoSms implements CanalEnvioCodigo {

    private final ConfiguracaoDispositivo properties;
    private final Map<String, FornecedorEnvioSms> fornecedores;

    public CanalEnvioCodigoSms(ConfiguracaoDispositivo properties, List<FornecedorEnvioSms> fornecedores) {
        this.properties = properties;
        this.fornecedores = construirMapaFornecedores(fornecedores);
        String fornecedorConfigurado = properties.getOnboarding().getSmsFornecedor();
        if (properties.getOnboarding().isSmsHabilitado()
                && !this.fornecedores.containsKey(fornecedorConfigurado)) {
            throw new IllegalStateException("Fornecedor de SMS nao configurado: " + fornecedorConfigurado);
        }
    }

    @Override
    public CanalVerificacao canal() {
        return CanalVerificacao.SMS;
    }

    @Override
    public void enviar(RegistroDispositivo registro, String destino, String codigo) {
        String identificador = properties.getOnboarding().getSmsFornecedor();
        FornecedorEnvioSms fornecedor = fornecedores.get(identificador);
        if (fornecedor == null) {
            throw new FornecedorEnvioSmsNaoConfiguradoException(identificador);
        }
        fornecedor.enviarSms(registro, destino, codigo);
    }

    private Map<String, FornecedorEnvioSms> construirMapaFornecedores(List<FornecedorEnvioSms> fornecedores) {
        Map<String, FornecedorEnvioSms> mapa = new HashMap<>();
        for (FornecedorEnvioSms fornecedor : fornecedores) {
            mapa.put(fornecedor.identificador(), fornecedor);
        }
        return Map.copyOf(mapa);
    }
}
