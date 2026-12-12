package com.eickrono.api.identidade.infraestrutura.configuracao;

import static org.assertj.core.api.Assertions.assertThat;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigo;
import com.eickrono.api.identidade.aplicacao.servico.FornecedorEnvioSms;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class CanalEnvioSmsConfiguracaoTest {

    @Test
    void deveRegistrarCanalSmsComFornecedorDeLogNoPerfilLocal() {
        DispositivoProperties properties = new DispositivoProperties();
        properties.getOnboarding().setSmsHabilitado(true);
        properties.getOnboarding().setSmsFornecedor("log");

        try (AnnotationConfigApplicationContext contexto = new AnnotationConfigApplicationContext()) {
            contexto.registerBean(ConfiguracaoDispositivo.class, () -> properties);
            contexto.register(CanalEnvioSmsConfiguracao.class);
            contexto.refresh();

            assertThat(contexto.getBean(CanalEnvioCodigo.class).canal()).isEqualTo(CanalVerificacao.SMS);
            assertThat(contexto.getBean(FornecedorEnvioSms.class).identificador()).isEqualTo("log");
        }
    }
}
