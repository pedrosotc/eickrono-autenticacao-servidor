package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeAutenticada;
import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.PerfilIdentidade;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import com.eickrono.api.identidade.aplicacao.porta.saida.FormaAcessoRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.PerfilIdentidadeRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.PessoaRepositorioPortaSaida;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Provisiona e sincroniza a identidade raiz (Pessoa) e a projeção legada de PerfilIdentidade.
 */
public class ProvisionamentoIdentidadeService {

    private static final String PROVEDOR_EMAIL = "EMAIL";

    private final PessoaRepositorioPortaSaida pessoaRepositorio;
    private final FormaAcessoRepositorioPortaSaida formaAcessoRepositorio;
    private final PerfilIdentidadeRepositorioPortaSaida perfilIdentidadeRepositorio;

    public ProvisionamentoIdentidadeService(PessoaRepositorioPortaSaida pessoaRepositorio,
                                            FormaAcessoRepositorioPortaSaida formaAcessoRepositorio,
                                            PerfilIdentidadeRepositorioPortaSaida perfilIdentidadeRepositorio) {
        this.pessoaRepositorio = pessoaRepositorio;
        this.formaAcessoRepositorio = formaAcessoRepositorio;
        this.perfilIdentidadeRepositorio = perfilIdentidadeRepositorio;
    }

    public Pessoa provisionarOuAtualizar(final IdentidadeAutenticada identidade) {
        IdentidadeAutenticada identidadeObrigatoria = Objects.requireNonNull(
                identidade,
                "identidade é obrigatória");
        return provisionarOuAtualizar(
                identidadeObrigatoria.sub(),
                identidadeObrigatoria.email(),
                identidadeObrigatoria.nome(),
                identidadeObrigatoria.perfis(),
                identidadeObrigatoria.papeis(),
                OffsetDateTime.now());
    }

    public Pessoa provisionarOuAtualizar(String sub, String email, String nome, Set<String> perfis,
                                         Set<String> papeis, OffsetDateTime atualizadoEm) {
        return provisionarOuAtualizarInterno(sub, email, nome, perfis, papeis, atualizadoEm, true);
    }

    public Pessoa provisionarCadastroPendente(final String sub,
                                              final String email,
                                              final String nome,
                                              final OffsetDateTime atualizadoEm) {
        return provisionarOuAtualizarInterno(sub, email, nome, Set.of(), Set.of(), atualizadoEm, false);
    }

    public Pessoa confirmarEmailCadastro(final String sub,
                                         final String email,
                                         final String nomeCompleto,
                                         final OffsetDateTime confirmadoEm) {
        return provisionarOuAtualizarInterno(
                sub,
                email,
                nomeCompleto,
                Set.of(),
                Set.of(),
                confirmadoEm,
                true
        );
    }

    private Pessoa provisionarOuAtualizarInterno(final String sub,
                                                 final String email,
                                                 final String nome,
                                                 final Set<String> perfis,
                                                 final Set<String> papeis,
                                                 final OffsetDateTime atualizadoEm,
                                                 final boolean emailVerificado) {
        String subNormalizado = obrigatorio(sub, "sub");
        String emailNormalizado = obrigatorio(email, "email").toLowerCase(Locale.ROOT);
        String nomeNormalizado = obrigatorio(nome, "nome");
        OffsetDateTime instante = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");

        Pessoa pessoa = pessoaRepositorio.findBySub(subNormalizado)
                .map(existente -> {
                    existente.atualizar(emailNormalizado, nomeNormalizado, perfis, papeis, instante);
                    return existente;
                })
                .orElseGet(() -> new Pessoa(subNormalizado, emailNormalizado, nomeNormalizado, perfis, papeis, instante));

        Pessoa salva = salvarPessoa(pessoa);
        sincronizarFormaAcessoEmail(salva, emailNormalizado, instante, emailVerificado);
        sincronizarPerfilLegado(salva);
        return salva;
    }

    public FormaAcesso registrarFormaAcessoSocial(Pessoa pessoa, String provedor, String identificador,
                                                  OffsetDateTime vinculadoEm) {
        Pessoa pessoaObrigatoria = Objects.requireNonNull(pessoa, "pessoa é obrigatória");
        String provedorNormalizado = obrigatorio(provedor, "provedor").toUpperCase(Locale.ROOT);
        String identificadorNormalizado = obrigatorio(identificador, "identificador");
        OffsetDateTime instante = Objects.requireNonNull(vinculadoEm, "vinculadoEm é obrigatório");

        Optional<FormaAcesso> conflito = formaAcessoRepositorio.findByTipoAndProvedorAndIdentificador(
                TipoFormaAcesso.SOCIAL, provedorNormalizado, identificadorNormalizado);
        if (conflito.isPresent()) {
            FormaAcesso forma = conflito.orElseThrow();
            if (!Objects.equals(forma.getPessoa().getId(), pessoaObrigatoria.getId())) {
                throw new IllegalStateException("Forma de acesso social já vinculada a outra pessoa");
            }
            return forma;
        }

        FormaAcesso forma = new FormaAcesso(
                pessoaObrigatoria,
                TipoFormaAcesso.SOCIAL,
                provedorNormalizado,
                identificadorNormalizado,
                false,
                instante,
                instante);
        return formaAcessoRepositorio.save(forma);
    }

    public Optional<Pessoa> localizarPessoaPorSub(String sub) {
        if (sub == null || sub.isBlank()) {
            return Optional.empty();
        }
        return pessoaRepositorio.findBySub(sub.trim());
    }

    private void sincronizarFormaAcessoEmail(final Pessoa pessoa,
                                             final String email,
                                             final OffsetDateTime atualizadoEm,
                                             final boolean emailVerificado) {
        Optional<FormaAcesso> conflito = formaAcessoRepositorio.findByTipoAndProvedorAndIdentificador(
                TipoFormaAcesso.EMAIL_SENHA, PROVEDOR_EMAIL, email);
        if (conflito.isPresent() && !Objects.equals(conflito.orElseThrow().getPessoa().getId(), pessoa.getId())) {
            throw new IllegalStateException("E-mail já vinculado a outra pessoa");
        }

        FormaAcesso forma = formaAcessoRepositorio
                .findByPessoaAndTipoAndPrincipalTrue(pessoa, TipoFormaAcesso.EMAIL_SENHA)
                .orElseGet(() -> new FormaAcesso(
                        pessoa,
                        TipoFormaAcesso.EMAIL_SENHA,
                        PROVEDOR_EMAIL,
                        email,
                        true,
                        atualizadoEm,
                        atualizadoEm));

        forma.atualizarIdentificador(email, true, emailVerificado ? atualizadoEm : null);
        formaAcessoRepositorio.save(forma);
    }

    private Pessoa salvarPessoa(Pessoa pessoa) {
        return Objects.requireNonNull(
                pessoaRepositorio.save(Objects.requireNonNull(pessoa, "pessoa é obrigatória")),
                "pessoa salva é obrigatória");
    }

    private void sincronizarPerfilLegado(Pessoa pessoa) {
        PerfilIdentidade perfil = perfilIdentidadeRepositorio.buscarPorSub(pessoa.getSub())
                .orElseGet(() -> new PerfilIdentidade(
                        pessoa.getSub(),
                        pessoa.getEmail(),
                        pessoa.getNome(),
                        pessoa.getPerfis(),
                        pessoa.getPapeis(),
                        pessoa.getAtualizadoEm()));
        perfil.atualizarPerfil(
                pessoa.getEmail(),
                pessoa.getNome(),
                pessoa.getPerfis(),
                pessoa.getPapeis(),
                pessoa.getAtualizadoEm());
        perfilIdentidadeRepositorio.salvar(perfil);
    }

    private String obrigatorio(String valor, String nomeCampo) {
        String texto = Objects.requireNonNull(valor, nomeCampo + " é obrigatório").trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " é obrigatório");
        }
        return texto;
    }
}
