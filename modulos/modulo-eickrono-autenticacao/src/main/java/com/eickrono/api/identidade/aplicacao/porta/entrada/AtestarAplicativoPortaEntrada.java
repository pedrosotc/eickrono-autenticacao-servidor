package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.ComprovanteAtestacaoAppEntrada;
import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoAtestacaoAppConcluida;
import com.eickrono.api.identidade.dominio.modelo.OperacaoAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import java.util.UUID;

/**
 * Expõe os casos de uso de emissão e validação de atestação de aplicativo.
 *
 * <p>Adaptadores de entrada dependem deste contrato, sem conhecer a classe que
 * orquestra a persistência e os validadores externos.</p>
 */
public interface AtestarAplicativoPortaEntrada {

    /**
     * Cria um desafio de atestação associado ao contexto recebido.
     *
     * @param operacao operação protegida pela atestação
     * @param plataforma plataforma móvel solicitante
     * @param usuarioSub identificador opcional do usuário autenticado
     * @param pessoaIdPerfil identificador opcional do perfil da pessoa
     * @param cadastroId identificador opcional do cadastro em curso
     * @param registroDispositivoId identificador opcional do dispositivo
     * @param ipSolicitante endereço IP observado na requisição
     * @param userAgentSolicitante agente do cliente observado na requisição
     * @return desafio gerado, incluindo prazo e dados exigidos pelo cliente
     */
    DesafioAtestacaoGerado gerarDesafio(OperacaoAtestacaoApp operacao, PlataformaAtestacaoApp plataforma,
            String usuarioSub, Long pessoaIdPerfil, UUID cadastroId, UUID registroDispositivoId,
            String ipSolicitante, String userAgentSolicitante);

    /**
     * Valida o comprovante apresentado pelo aplicativo.
     *
     * @param comprovante dados de atestação recebidos do cliente
     * @return resultado consolidado da validação
     */
    ValidacaoAtestacaoAppConcluida validarComprovante(ComprovanteAtestacaoAppEntrada comprovante);
}
