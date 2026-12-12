package com.eickrono.servidor.autorizacao.infraestrutura.configuracao;

import com.eickrono.servidor.autorizacao.adaptador.entrada.rest.EstadoRuntimeRealmResourceProvider;
import com.eickrono.servidor.autorizacao.adaptador.saida.keycloak.ProvedoresSociaisKeycloakAdaptador;
import com.eickrono.servidor.autorizacao.adaptador.saida.runtime.EstadoRuntimePropriedadesAdaptador;
import com.eickrono.servidor.autorizacao.aplicacao.caso_uso.ConsultarEstadoRuntimeCasoUso;
import com.eickrono.servidor.autorizacao.aplicacao.caso_uso.ConsultarProvedoresSociaisRuntimeCasoUso;
import org.keycloak.Config.Scope;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.services.resource.RealmResourceProvider;
import org.keycloak.services.resource.RealmResourceProviderFactory;

/**
 * Composition Root do recurso REST de estado do runtime no Keycloak.
 *
 * <p>Esta é a única classe que conhece as implementações concretas das portas
 * e as conecta aos adaptadores de entrada para cada sessão recebida.</p>
 */
public final class EstadoRuntimeRealmResourceProviderFactory
        implements RealmResourceProviderFactory {

    /** Identificador público usado pelo SPI do Keycloak. */
    public static final String PROVIDER_ID = "eickrono-runtime";

    /**
     * Cria o recurso REST e monta o fluxo hexagonal para a sessão informada.
     *
     * @param session sessão técnica ativa fornecida pelo Keycloak.
     * @return provedor de recurso REST pronto para atender a requisição.
     */
    @Override
    public RealmResourceProvider create(final KeycloakSession session) {
        return new EstadoRuntimeRealmResourceProvider(
                new ConsultarEstadoRuntimeCasoUso(new EstadoRuntimePropriedadesAdaptador()),
                new ConsultarProvedoresSociaisRuntimeCasoUso(
                        new ProvedoresSociaisKeycloakAdaptador(
                                session)));
    }

    /**
     * Inicializa o SPI sem parâmetros adicionais de configuração.
     *
     * @param config configuração fornecida pelo Keycloak, atualmente não utilizada.
     */
    @Override
    public void init(final Scope config) {
        // A composição do recurso não exige configuração adicional do SPI.
    }

    /**
     * Executa a inicialização posterior do SPI, quando necessária.
     *
     * @param factory fábrica global de sessões fornecida pelo Keycloak.
     */
    @Override
    public void postInit(final KeycloakSessionFactory factory) {
        // Não há recursos globais a preparar após a inicialização do Keycloak.
    }

    /**
     * Libera recursos globais associados à fábrica quando o Keycloak encerra.
     */
    @Override
    public void close() {
        // A fábrica não mantém recursos globais abertos.
    }

    /**
     * Retorna o identificador público registrado no SPI do Keycloak.
     *
     * @return identificador {@value #PROVIDER_ID} do provedor.
     */
    @Override
    public String getId() {
        return PROVIDER_ID;
    }
}
