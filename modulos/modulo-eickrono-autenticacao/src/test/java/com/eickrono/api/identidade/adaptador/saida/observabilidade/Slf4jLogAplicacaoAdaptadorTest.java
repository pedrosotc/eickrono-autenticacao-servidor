package com.eickrono.api.identidade.adaptador.saida.observabilidade;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.core.read.ListAppender;
import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoService;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class Slf4jLogAplicacaoAdaptadorTest {

    @Test
    void devePreservarOsNiveisEArgumentosDasMensagens() {
        Logger logger = (Logger) LoggerFactory.getLogger(RegistroDispositivoService.class);
        ListAppender<ch.qos.logback.classic.spi.ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            Slf4jLogAplicacaoAdaptador adaptador = new Slf4jLogAplicacaoAdaptador();
            adaptador.registrar(RegistroDispositivoService.class, NivelLogAplicacao.INFO, "registro {}", "confirmado");
            adaptador.registrar(RegistroDispositivoService.class, NivelLogAplicacao.AVISO, "token {}", "ausente");
            adaptador.registrar(RegistroDispositivoService.class, NivelLogAplicacao.ERRO, "cadastro {}", "falhou");

            assertThat(appender.list)
                    .extracting(ch.qos.logback.classic.spi.ILoggingEvent::getLevel)
                    .containsExactly(Level.INFO, Level.WARN, Level.ERROR);
            assertThat(appender.list)
                    .extracting(ch.qos.logback.classic.spi.ILoggingEvent::getFormattedMessage)
                    .containsExactly("registro confirmado", "token ausente", "cadastro falhou");
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }
}
