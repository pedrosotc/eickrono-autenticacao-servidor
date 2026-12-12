package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.util.List;
import java.util.Objects;

public class VinculosSociaisInternosServico {

    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    private final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak;

    public VinculosSociaisInternosServico(
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak) {
        this.clienteAdministracaoCadastroKeycloak = Objects.requireNonNull(
                clienteAdministracaoCadastroKeycloak,
                "clienteAdministracaoCadastroKeycloak é obrigatório"
        );
        this.clienteAdministracaoVinculosSociaisKeycloak = Objects.requireNonNull(
                clienteAdministracaoVinculosSociaisKeycloak,
                "clienteAdministracaoVinculosSociaisKeycloak é obrigatório"
        );
    }

    public void vincular(final String subjectRemoto,
                         final ProvedorVinculoSocial provedor,
                         final String identificadorExterno,
                         final String nomeUsuarioExterno) {
        clienteAdministracaoCadastroKeycloak.vincularIdentidadeFederada(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"),
                new IdentidadeFederadaKeycloak(
                        Objects.requireNonNull(provedor, "provedor é obrigatório"),
                        identificadorExterno,
                        nomeUsuarioExterno
                )
        );
    }

    public List<IdentidadeFederadaKeycloak> listar(final String subjectRemoto) {
        return clienteAdministracaoVinculosSociaisKeycloak.listarIdentidadesFederadas(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório")
        );
    }

    public void remover(final String subjectRemoto, final ProvedorVinculoSocial provedor) {
        clienteAdministracaoVinculosSociaisKeycloak.removerIdentidadeFederada(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"),
                Objects.requireNonNull(provedor, "provedor é obrigatório")
        );
    }
}
