package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.DesafioAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Define a sincronização de dados multiapp exigida pelos fluxos da aplicação. */
public interface SincronizacaoModeloMultiappPortaSaida {

    long assegurarClienteEcossistemaParaSistemaSolicitante(String sistemaSolicitante, OffsetDateTime momento);

    void removerCadastro(UUID cadastroId);

    void sincronizarCadastro(CadastroConta cadastroConta);

    void sincronizarRecuperacaoSenha(RecuperacaoSenha recuperacaoSenha);

    void sincronizarRegistroDispositivo(RegistroDispositivo registro);

    void sincronizarDispositivoIdentidade(DispositivoIdentidade dispositivo);

    void sincronizarTokenDispositivo(TokenDispositivo token);

    void sincronizarDesafioAtestacao(DesafioAtestacaoApp desafio);
}
