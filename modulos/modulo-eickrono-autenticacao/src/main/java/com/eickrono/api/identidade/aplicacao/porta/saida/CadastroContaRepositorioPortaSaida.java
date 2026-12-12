package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface CadastroContaRepositorioPortaSaida {

    Optional<CadastroConta> buscarPorCadastroId(UUID cadastroId);

    Optional<CadastroConta> buscarPorEmailPrincipal(String emailPrincipal);

    Optional<CadastroConta> buscarPorUsuarioIgnorandoCaixa(String usuario);

    Optional<CadastroConta> buscarPorSubjectRemoto(String subjectRemoto);

    List<CadastroConta> listarPorStatusECriadoAntes(StatusCadastroConta status, OffsetDateTime criadoEm);

    CadastroConta registrar(CadastroConta cadastroConta);

    void atualizar(CadastroConta cadastroConta);

    void remover(CadastroConta cadastroConta);
}
