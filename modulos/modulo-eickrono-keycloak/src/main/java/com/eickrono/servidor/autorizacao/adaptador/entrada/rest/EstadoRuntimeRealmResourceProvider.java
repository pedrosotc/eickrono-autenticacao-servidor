package com.eickrono.servidor.autorizacao.adaptador.entrada.rest;

import com.eickrono.servidor.autorizacao.adaptador.entrada.rest.resposta.EstadoRuntimeResposta;
import com.eickrono.servidor.autorizacao.adaptador.entrada.rest.resposta.ProvedorSocialRuntimeResposta;
import com.eickrono.servidor.autorizacao.adaptador.entrada.rest.resposta.ProvedoresSociaisRuntimeResposta;
import com.eickrono.servidor.autorizacao.aplicacao.porta.entrada.ConsultarEstadoRuntimePortaEntrada;
import com.eickrono.servidor.autorizacao.aplicacao.porta.entrada.ConsultarProvedoresSociaisRuntimePortaEntrada;
import com.eickrono.servidor.autorizacao.dominio.modelo.EstadoRuntime;
import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedorSocialRuntime;
import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedoresSociaisRuntime;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Objects;
import org.keycloak.services.resource.RealmResourceProvider;

/**
 * Adaptador de entrada REST para consultar o runtime.
 *
 * <p>A classe recebe somente portas de entrada e traduz os modelos de domínio
 * para contratos HTTP, sem conhecer casos de uso concretos ou adaptadores de
 * saída. Não é registrado via SPI (sem @Path) — o factory do pacote versao
 * é o ponto de entrada ativo.</p>
 */
// shortcut: @Path removido para evitar conflito de rotas JAX-RS com o provider do pacote versao; restaurar quando o factory do configuracao for registrado no SPI
public final class EstadoRuntimeRealmResourceProvider implements RealmResourceProvider {

    private final ConsultarEstadoRuntimePortaEntrada consultarEstadoRuntimePortaEntrada;
    private final ConsultarProvedoresSociaisRuntimePortaEntrada consultarProvedoresSociaisRuntimePortaEntrada;

    /**
     * Cria o adaptador REST com os contratos de entrada necessários.
     *
     * @param consultarEstadoRuntimePortaEntrada porta para consultar estado do runtime.
     * @param consultarProvedoresSociaisRuntimePortaEntrada porta para consultar provedores sociais.
     * @throws NullPointerException quando qualquer porta for nula.
     */
    public EstadoRuntimeRealmResourceProvider(
            final ConsultarEstadoRuntimePortaEntrada consultarEstadoRuntimePortaEntrada,
            final ConsultarProvedoresSociaisRuntimePortaEntrada consultarProvedoresSociaisRuntimePortaEntrada) {
        this.consultarEstadoRuntimePortaEntrada = Objects.requireNonNull(
                consultarEstadoRuntimePortaEntrada,
                "A porta de entrada do estado de runtime não pode ser nula.");
        this.consultarProvedoresSociaisRuntimePortaEntrada = Objects.requireNonNull(
                consultarProvedoresSociaisRuntimePortaEntrada,
                "A porta de entrada de provedores sociais não pode ser nula.");
    }

    /**
     * Expõe este próprio adaptador como recurso JAX-RS para o Keycloak.
     *
     * @return recurso REST configurado com as portas de entrada.
     */
    @Override
    public Object getResource() {
        return this;
    }

    /**
     * Libera o recurso após o término da requisição do Keycloak.
     */
    @Override
    public void close() {
        // As portas são criadas por requisição e não mantêm recursos a liberar.
    }

    /**
     * Retorna os metadados de versão e disponibilidade do runtime atual.
     *
     * @return resposta HTTP 200 contendo o contrato REST de estado do runtime.
     */
    @GET
    @Path("estado")
    @Produces(MediaType.APPLICATION_JSON)
    public Response consultarEstado() {
        final EstadoRuntime estado = consultarEstadoRuntimePortaEntrada.consultar();
        return Response.ok(new EstadoRuntimeResposta(
                estado.servico(),
                estado.status(),
                estado.versao(),
                estado.buildTime())).build();
    }

    /**
     * Retorna os provedores sociais disponíveis no realm da requisição.
     *
     * @return resposta HTTP 200 com os provedores sociais mapeados para REST.
     */
    @GET
    @Path("provedores-sociais")
    @Produces(MediaType.APPLICATION_JSON)
    public Response consultarProvedoresSociais() {
        final ProvedoresSociaisRuntime provedores = consultarProvedoresSociaisRuntimePortaEntrada.consultar();
        return Response.ok(new ProvedoresSociaisRuntimeResposta(
                provedores.provedores().stream()
                        .map(EstadoRuntimeRealmResourceProvider::mapearProvedorSocial)
                        .toList())).build();
    }

    /**
     * Traduz um provedor de domínio para seu contrato REST isolado.
     *
     * @param provedor modelo de domínio retornado pela aplicação.
     * @return DTO de resposta correspondente ao provedor informado.
     */
    private static ProvedorSocialRuntimeResposta mapearProvedorSocial(
            final ProvedorSocialRuntime provedor) {
        return new ProvedorSocialRuntimeResposta(provedor.alias(), provedor.habilitado());
    }
}
