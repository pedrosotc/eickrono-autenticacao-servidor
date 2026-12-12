package com.eickrono.api.identidade.adaptador.saida.observabilidade;

import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;

import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Adapta eventos operacionais da aplicação ao SLF4J. */
@Component
public class Slf4jLogAplicacaoAdaptador implements LogAplicacaoPortaSaida {

    @Override
    public void registrar(final Class<?> origem,
                          final NivelLogAplicacao nivel,
                          final String mensagem,
                          final Object... argumentos) {
        var logger = LoggerFactory.getLogger(origem);
        if (nivel == NivelLogAplicacao.INFO) {
            logger.info(mensagem, argumentos);
        } else if (nivel == NivelLogAplicacao.AVISO) {
            logger.warn(mensagem, argumentos);
        } else {
            logger.error(mensagem, argumentos);
        }
    }
}
