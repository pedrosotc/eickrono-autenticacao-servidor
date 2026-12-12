package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "registro_dispositivo")
public class RegistroDispositivoJpa {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "usuario_sub")
    private String usuarioSub;

    @Column(name = "pessoa_id_perfil")
    private Long pessoaIdPerfil;

    @Column(nullable = false)
    private String email;

    @Column
    private String telefone;

    @Column(nullable = false)
    private String fingerprint;

    @Column(nullable = false)
    private String plataforma;

    @Column(name = "versao_app")
    private String versaoAplicativo;

    @Column(name = "chave_publica")
    private String chavePublica;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusRegistroDispositivo status;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "expira_em", nullable = false)
    private OffsetDateTime expiraEm;

    @Column(name = "confirmado_em")
    private OffsetDateTime confirmadoEm;

    @Column(name = "cancelado_em")
    private OffsetDateTime canceladoEm;

    @Column(name = "reenvios", nullable = false)
    private int reenvios;

    @OneToMany(mappedBy = "registro", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<CodigoVerificacaoJpa> codigos = new HashSet<>();

    protected RegistroDispositivoJpa() {
    }

    RegistroDispositivoJpa(RegistroDispositivo registro) {
        this.id = registro.getId();
        atualizar(registro);
    }

    void atualizar(RegistroDispositivo registro) {
        this.usuarioSub = registro.getUsuarioSub().orElse(null);
        this.pessoaIdPerfil = registro.getPessoaIdPerfil().orElse(null);
        this.email = registro.getEmail();
        this.telefone = registro.getTelefone().orElse(null);
        this.fingerprint = registro.getFingerprint();
        this.plataforma = registro.getPlataforma();
        this.versaoAplicativo = registro.getVersaoAplicativo().orElse(null);
        this.chavePublica = registro.getChavePublica().orElse(null);
        this.status = registro.getStatus();
        this.criadoEm = registro.getCriadoEm();
        this.expiraEm = registro.getExpiraEm();
        this.confirmadoEm = registro.getConfirmadoEm().orElse(null);
        this.canceladoEm = registro.getCanceladoEm().orElse(null);
        this.reenvios = registro.getReenvios();
        atualizarCodigos(registro);
    }

    private void atualizarCodigos(RegistroDispositivo registro) {
        Map<UUID, CodigoVerificacaoJpa> existentes = new HashMap<>();
        for (CodigoVerificacaoJpa codigo : codigos) {
            existentes.put(codigo.getId(), codigo);
        }

        Set<UUID> idsMantidos = new HashSet<>();
        Set<CodigoVerificacaoJpa> codigosAtualizados = new HashSet<>();
        for (CodigoVerificacao codigo : registro.getCodigos()) {
            CodigoVerificacaoJpa entidade = existentes.get(codigo.getId());
            if (entidade == null) {
                entidade = new CodigoVerificacaoJpa(codigo, this);
            } else {
                entidade.atualizar(codigo, this);
            }
            idsMantidos.add(codigo.getId());
            codigosAtualizados.add(entidade);
        }
        codigos.removeIf(codigo -> !idsMantidos.contains(codigo.getId()));
        codigos.addAll(codigosAtualizados);
    }

    RegistroDispositivo paraDominio() {
        RegistroDispositivo registro = RegistroDispositivo.restaurar(
                id,
                usuarioSub,
                pessoaIdPerfil,
                email,
                telefone,
                fingerprint,
                plataforma,
                versaoAplicativo,
                chavePublica,
                status,
                criadoEm,
                expiraEm,
                confirmadoEm,
                canceladoEm,
                reenvios
        );
        for (CodigoVerificacaoJpa codigo : codigos) {
            registro.adicionarCodigo(codigo.paraDominio(registro));
        }
        return registro;
    }
}
