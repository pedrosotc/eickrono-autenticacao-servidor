package com.eickrono.api.identidade.aplicacao.modelo;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa os dados de negócio serializados para a pendência de provisionamento no produto.
 *
 * <p>O tipo pertence à aplicação porque descreve o conteúdo da operação pendente; o adaptador
 * de saída decide somente como entregar esse conteúdo ao sistema remoto.</p>
 *
 * @param pessoaIdCentral identificador central da pessoa provisionada.
 * @param cadastroId identificador do cadastro que originou a pendência.
 * @param subPessoa subject remoto vinculado à pessoa.
 * @param tipoPessoa classificação da pessoa cadastrada.
 * @param nomePessoaAtual nome atual da pessoa.
 * @param nomeFantasiaPessoaAtual nome fantasia, quando houver.
 * @param identificadorPublicoSistema identificador público no sistema solicitante.
 * @param sexo sexo declarado, quando houver.
 * @param paisNascimento país de nascimento, quando informado.
 * @param dataNascimento data de nascimento, quando informada.
 * @param emailPessoaAtual e-mail principal da pessoa.
 * @param telefonePessoaAtual telefone principal da pessoa.
 * @param canalValidacaoTelefone canal usado na validação telefônica.
 */
public record ProvisionamentoPerfilSistemaProdutoPayload(
        Long pessoaIdCentral,
        String cadastroId,
        String subPessoa,
        String tipoPessoa,
        String nomePessoaAtual,
        String nomeFantasiaPessoaAtual,
        String identificadorPublicoSistema,
        String sexo,
        String paisNascimento,
        LocalDate dataNascimento,
        String emailPessoaAtual,
        String telefonePessoaAtual,
        String canalValidacaoTelefone) {

    /**
     * Cria o payload da pendência com os dados consolidados do cadastro.
     *
     * @param cadastroConta agregado de cadastro já validado.
     * @param pessoaIdCentral identificador central atribuído à pessoa.
     * @return payload serializável para a pendência de integração.
     */
    public static ProvisionamentoPerfilSistemaProdutoPayload deCadastro(
            final CadastroConta cadastroConta,
            final Long pessoaIdCentral) {
        CadastroConta cadastro = Objects.requireNonNull(cadastroConta, "cadastroConta é obrigatório");
        return new ProvisionamentoPerfilSistemaProdutoPayload(
                Objects.requireNonNull(pessoaIdCentral, "pessoaIdCentral é obrigatório"),
                cadastro.getCadastroId().toString(),
                cadastro.getSubjectRemoto(),
                cadastro.getTipoPessoa().name(),
                cadastro.getNomeCompleto(),
                cadastro.getNomeFantasia(),
                cadastro.getUsuario(),
                cadastro.getSexo() == null ? null : cadastro.getSexo().name(),
                cadastro.getPaisNascimento(),
                cadastro.getDataNascimento(),
                cadastro.getEmailPrincipal(),
                cadastro.getTelefonePrincipal(),
                cadastro.getCanalValidacaoTelefone() == null
                        ? null
                        : cadastro.getCanalValidacaoTelefone().name());
    }
}
