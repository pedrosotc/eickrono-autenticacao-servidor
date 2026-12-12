package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.adaptador.saida.sms.FornecedorEnvioSmsLog;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigo;
import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigoSms;
import com.eickrono.api.identidade.aplicacao.servico.FornecedorEnvioSms;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class CanalEnvioSmsConfiguracao {

    @Bean
    public CanalEnvioCodigo canalEnvioCodigoSms(
            ConfiguracaoDispositivo configuracaoDispositivo,
            List<FornecedorEnvioSms> fornecedores) {
        return new CanalEnvioCodigoSms(configuracaoDispositivo, fornecedores);
    }

    @Bean
    @Profile("!hml & !stg & !prod")
    public FornecedorEnvioSms fornecedorEnvioSmsLog() {
        return new FornecedorEnvioSmsLog();
    }
}
