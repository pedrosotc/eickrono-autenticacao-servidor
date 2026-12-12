package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import com.eickrono.api.identidade.aplicacao.porta.saida.FormaAcessoRepositorioPortaSaida;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class FormaAcessoJpaAdaptador implements FormaAcessoRepositorioPortaSaida {

    private final FormaAcessoJpaRepositorio jpaRepositorio;
    private final PessoaJpaRepositorio pessoaJpaRepositorio;

    public FormaAcessoJpaAdaptador(FormaAcessoJpaRepositorio jpaRepositorio,
                                   PessoaJpaRepositorio pessoaJpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
        this.pessoaJpaRepositorio = pessoaJpaRepositorio;
    }

    @Override
    @Transactional
    public FormaAcesso save(FormaAcesso formaAcesso) {
        FormaAcessoJpa entidade = formaAcesso.getId() == null
                ? new FormaAcessoJpa(formaAcesso, pessoaJpa(formaAcesso.getPessoa()))
                : jpaRepositorio.findById(formaAcesso.getId())
                        .map(existente -> {
                            existente.atualizar(formaAcesso, pessoaJpa(formaAcesso.getPessoa()));
                            return existente;
                        })
                        .orElseGet(() -> new FormaAcessoJpa(formaAcesso, pessoaJpa(formaAcesso.getPessoa())));
        return jpaRepositorio.save(entidade).paraDominio();
    }

    @Override
    public List<FormaAcesso> findAll() {
        return jpaRepositorio.findAll().stream().map(FormaAcessoJpa::paraDominio).toList();
    }

    @Override
    @Transactional
    public void deleteAll() {
        jpaRepositorio.deleteAll();
    }

    @Override
    @Transactional
    public void deleteAll(Iterable<FormaAcesso> formasAcesso) {
        List<Long> ids = new ArrayList<>();
        for (FormaAcesso formaAcesso : formasAcesso) {
            ids.add(formaAcesso.getId());
        }
        jpaRepositorio.deleteAllById(ids);
    }

    @Override
    public Optional<FormaAcesso> findByTipoAndProvedorAndIdentificador(
            TipoFormaAcesso tipo, String provedor, String identificador) {
        return jpaRepositorio.findByTipoAndProvedorAndIdentificador(tipo, provedor, identificador)
                .map(FormaAcessoJpa::paraDominio);
    }

    @Override
    public Optional<FormaAcesso> findByPessoaAndTipoAndPrincipalTrue(Pessoa pessoa, TipoFormaAcesso tipo) {
        return jpaRepositorio.findByPessoaAndTipoAndPrincipalTrue(pessoaJpa(pessoa), tipo)
                .map(FormaAcessoJpa::paraDominio);
    }

    @Override
    public List<FormaAcesso> findByPessoa(Pessoa pessoa) {
        return jpaRepositorio.findByPessoa(pessoaJpa(pessoa)).stream().map(FormaAcessoJpa::paraDominio).toList();
    }

    private PessoaJpa pessoaJpa(Pessoa pessoa) {
        Long pessoaId = Objects.requireNonNull(pessoa.getId(), "id da pessoa é obrigatório");
        return pessoaJpaRepositorio.getReferenceById(pessoaId);
    }
}
