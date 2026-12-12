package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroContaRepositorioPortaSaida;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class CadastroContaJpaAdaptador implements CadastroContaRepositorioPortaSaida {

    private final CadastroContaJpaRepositorio jpaRepositorio;

    public CadastroContaJpaAdaptador(CadastroContaJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public Optional<CadastroConta> buscarPorCadastroId(UUID cadastroId) {
        return jpaRepositorio.findByCadastroId(cadastroId).map(CadastroContaJpa::paraDominio);
    }

    @Override
    public Optional<CadastroConta> buscarPorEmailPrincipal(String emailPrincipal) {
        return jpaRepositorio.findByEmailPrincipal(emailPrincipal).map(CadastroContaJpa::paraDominio);
    }

    @Override
    public Optional<CadastroConta> buscarPorUsuarioIgnorandoCaixa(String usuario) {
        return jpaRepositorio.findByUsuarioIgnoreCase(usuario).map(CadastroContaJpa::paraDominio);
    }

    @Override
    public Optional<CadastroConta> buscarPorSubjectRemoto(String subjectRemoto) {
        return jpaRepositorio.findBySubjectRemoto(subjectRemoto).map(CadastroContaJpa::paraDominio);
    }

    @Override
    public List<CadastroConta> listarPorStatusECriadoAntes(StatusCadastroConta status, OffsetDateTime criadoEm) {
        return jpaRepositorio.findByStatusAndCriadoEmBefore(status, criadoEm).stream()
                .map(CadastroContaJpa::paraDominio)
                .toList();
    }

    @Override
    public CadastroConta registrar(CadastroConta cadastroConta) {
        return jpaRepositorio.save(new CadastroContaJpa(cadastroConta)).paraDominio();
    }

    @Override
    public void atualizar(CadastroConta cadastroConta) {
        CadastroContaJpa persistido = jpaRepositorio.findByCadastroId(cadastroConta.getCadastroId())
                .orElseThrow(() -> new IllegalStateException("O cadastro não existe mais."));
        persistido.atualizar(cadastroConta);
        jpaRepositorio.save(persistido);
    }

    @Override
    public void remover(CadastroConta cadastroConta) {
        jpaRepositorio.findByCadastroId(cadastroConta.getCadastroId()).ifPresent(jpaRepositorio::delete);
    }
}
