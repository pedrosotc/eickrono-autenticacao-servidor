package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;
import com.eickrono.api.identidade.aplicacao.porta.saida.AuditoriaEventoIdentidadeRepositorioPortaSaida;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AuditoriaEventoIdentidadeJpaAdaptador implements AuditoriaEventoIdentidadeRepositorioPortaSaida {

    private final EntityManager entityManager;

    public AuditoriaEventoIdentidadeJpaAdaptador(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void salvar(AuditoriaEventoIdentidade evento) {
        entityManager.persist(new AuditoriaEventoIdentidadeJpa(evento));
    }
}
