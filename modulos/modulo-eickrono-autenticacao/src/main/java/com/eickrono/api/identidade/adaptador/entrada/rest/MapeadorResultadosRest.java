package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.PerfilDto;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculoOrganizacionalDto;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculoSocialDto;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculosOrganizacionaisDto;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.VinculosSociaisDto;
import com.eickrono.api.identidade.aplicacao.comando.AtualizarAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.comando.ConfirmarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.comando.ReenviarCodigosDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.SolicitarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.comando.UploadAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ConfirmacaoRegistroDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.PerfilIdentidadeResultado;
import com.eickrono.api.identidade.aplicacao.resultado.RegistroDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoOrganizacionalResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoSocialResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosOrganizacionaisResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoAtestacaoAppConcluida;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.AtualizarAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.ConfirmacaoRegistroRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.ConfirmacaoRegistroResponse;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.ReenvioCodigoRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.RegistroDispositivoRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.RegistroDispositivoResponse;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.UploadAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.DispositivoSessaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.admin.ExclusaoCadastroProdutoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin.ExclusaoCadastroProdutoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin.AlvosExclusaoCadastroProdutoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin.ItemPlanoExclusaoCadastroProdutoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin.BloqueioExclusaoCadastroProdutoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.atestacao.DesafioAtestacaoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.atestacao.ValidacaoAtestacaoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao.IdentidadeFederadaInternaApiResposta;
import java.util.Objects;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Traduz contratos da aplicação para a representação HTTP e vice-versa.
 *
 * <p>Centralizar a conversão nesta borda impede que a aplicação dependa de
 * anotações, nomes ou tipos próprios do transporte REST.</p>
 */
public final class MapeadorResultadosRest {

    private MapeadorResultadosRest() {
        // Classe utilitária sem instâncias.
    }

    /**
     * Converte um resultado de perfil no corpo exposto pela API REST.
     *
     * @param resultado perfil produzido pela aplicação
     * @return DTO serializável da resposta HTTP
     */
    public static PerfilDto paraDto(final PerfilIdentidadeResultado resultado) {
        return new PerfilDto(
                resultado.sub(), resultado.email(), resultado.nome(), resultado.perfis(), resultado.papeis(),
                resultado.atualizadoEm());
    }

    /**
     * Converte vínculos organizacionais da aplicação para a resposta REST.
     *
     * @param resultado vínculos produzidos pela aplicação
     * @return DTO serializável da resposta HTTP
     */
    public static VinculosOrganizacionaisDto paraDto(final VinculosOrganizacionaisResultado resultado) {
        return new VinculosOrganizacionaisDto(resultado.vinculos().stream()
                .map(MapeadorResultadosRest::paraDto)
                .toList());
    }

    /**
     * Converte um vínculo organizacional no item exposto pela API REST.
     *
     * @param resultado vínculo produzido pela aplicação
     * @return DTO serializável do item HTTP
     */
    public static VinculoOrganizacionalDto paraDto(final VinculoOrganizacionalResultado resultado) {
        return new VinculoOrganizacionalDto(
                resultado.organizacaoId(), resultado.nomeOrganizacao(), resultado.conviteCodigo(),
                resultado.emailConvidado(), resultado.exigeContaSeparada(), resultado.vinculadoEm());
    }

    /**
     * Converte vínculos sociais da aplicação para a resposta REST.
     *
     * @param resultado vínculos produzidos pela aplicação
     * @return DTO serializável da resposta HTTP
     */
    public static VinculosSociaisDto paraDto(final VinculosSociaisResultado resultado) {
        return new VinculosSociaisDto(resultado.provedores().stream()
                .map(MapeadorResultadosRest::paraDto)
                .toList(), resultado.avatarPreferidoOrigem(), resultado.avatarPreferidoUrl());
    }

    /**
     * Converte as reivindicações do token de segurança no modelo de identidade usado pela aplicação.
     *
     * @param jwt principal autenticado pelo Spring Security
     * @return identidade autenticada sem dependência do tipo de token
     */
    public static IdentidadeAutenticada paraIdentidadeAutenticada(final Jwt jwt) {
        Jwt jwtLocal = Objects.requireNonNull(jwt, "jwt é obrigatório");
        return IdentidadeAutenticada.desdeReivindicacoes(jwtLocal.getSubject(), jwtLocal.getClaims());
    }

    /**
     * Converte um vínculo social no item exposto pela API REST.
     *
     * @param resultado vínculo produzido pela aplicação
     * @return DTO serializável do item HTTP
     */
    public static VinculoSocialDto paraDto(final VinculoSocialResultado resultado) {
        return new VinculoSocialDto(
                resultado.provedor(), resultado.suportado(), resultado.vinculado(), resultado.vinculadoEm(),
                resultado.identificadorMascarado(), resultado.nomeExibicaoExterno(), resultado.urlAvatarExterno(),
                resultado.avatarExternoAtualizadoEm(), resultado.avatarPrincipalNoProjeto(),
                resultado.statusAvatarSocial(), resultado.mensagemAvatarSocial());
    }

    /**
     * Converte a solicitação REST de avatar em comando de aplicação.
     *
     * @param requisicao corpo HTTP validado pelo adaptador de entrada
     * @return comando independente do transporte
     */
    public static AtualizarAvatarPreferidoComando paraComando(final AtualizarAvatarPreferidoApiRequest requisicao) {
        return new AtualizarAvatarPreferidoComando(
                requisicao.aplicacaoId(), requisicao.origem(), requisicao.provedor(), requisicao.url());
    }

    /**
     * Converte a solicitação REST de upload em comando de aplicação.
     *
     * @param requisicao corpo HTTP validado pelo adaptador de entrada
     * @return comando independente do transporte
     */
    public static UploadAvatarPreferidoComando paraComando(final UploadAvatarPreferidoApiRequest requisicao) {
        return new UploadAvatarPreferidoComando(
                requisicao.aplicacaoId(), requisicao.nomeArquivo(), requisicao.contentType(), requisicao.tamanhoBytes(),
                requisicao.conteudoBase64());
    }

    /**
     * Converte a identificação REST de uma instalação para comando de aplicação.
     *
     * @param requisicao dados de dispositivo enviados na requisição HTTP
     * @return comando independente de HTTP para operações de dispositivo
     */
    public static DispositivoSessaoComando paraComando(final DispositivoSessaoApiRequest requisicao) {
        return new DispositivoSessaoComando(
                requisicao.plataforma(), requisicao.aplicacaoId(), requisicao.identificadorInstalacao(),
                requisicao.modelo(), requisicao.fabricante(), requisicao.sistemaOperacional(), requisicao.versaoSistema(),
                requisicao.versaoApp());
    }

    /**
     * Converte a solicitação REST em comando de registro de dispositivo.
     *
     * @param requisicao corpo HTTP validado pelo adaptador de entrada
     * @return comando independente do transporte
     */
    public static SolicitarRegistroDispositivoComando paraComando(final RegistroDispositivoRequest requisicao) {
        return new SolicitarRegistroDispositivoComando(
                requisicao.getEmail(), requisicao.getTelefone(), requisicao.getFingerprint(),
                requisicao.getPlataforma(), requisicao.getVersaoAplicativo(), requisicao.getChavePublica());
    }

    /**
     * Converte a solicitação REST em comando de confirmação.
     *
     * @param requisicao corpo HTTP validado pelo adaptador de entrada
     * @return comando independente do transporte
     */
    public static ConfirmarRegistroDispositivoComando paraComando(final ConfirmacaoRegistroRequest requisicao) {
        return new ConfirmarRegistroDispositivoComando(requisicao.getCodigoSms(), requisicao.getCodigoEmail());
    }

    /**
     * Converte a solicitação REST em comando para reenvio de códigos.
     *
     * @param requisicao corpo HTTP validado pelo adaptador de entrada
     * @return comando independente do transporte
     */
    public static ReenviarCodigosDispositivoComando paraComando(final ReenvioCodigoRequest requisicao) {
        return new ReenviarCodigosDispositivoComando(requisicao.getReenviarSms(), requisicao.getReenviarEmail());
    }

    /**
     * Converte o registro criado pela aplicação na resposta REST.
     *
     * @param resultado registro pendente produzido pela aplicação
     * @return resposta serializável da API REST
     */
    public static RegistroDispositivoResponse paraDto(final RegistroDispositivoResultado resultado) {
        return new RegistroDispositivoResponse(
                resultado.registroId(), resultado.expiraEm(), nomeEnum(resultado.status()),
                resultado.canaisConfirmacao().stream().map(MapeadorResultadosRest::nomeEnum).toList());
    }

    /** Converte dados do desafio em valores independentes dos enums do domínio. */
    public static DesafioAtestacaoApiResposta paraDto(final DesafioAtestacaoGerado desafio) {
        return new DesafioAtestacaoApiResposta(
                desafio.identificadorDesafio(), desafio.desafioBase64(), desafio.expiraEm(),
                nomeEnum(desafio.operacao()), nomeEnum(desafio.plataforma()), nomeEnum(desafio.provedorEsperado()),
                desafio.numeroProjetoNuvemAndroid());
    }

    /** Converte a validação concluída em valores independentes dos enums do domínio. */
    public static ValidacaoAtestacaoApiResposta paraDto(final ValidacaoAtestacaoAppConcluida validacao) {
        return new ValidacaoAtestacaoApiResposta(
                validacao.validacaoLocal().identificadorDesafio(),
                validacao.statusValidacao(),
                nomeEnum(validacao.validacaoLocal().operacao()),
                nomeEnum(validacao.validacaoLocal().plataforma()),
                nomeEnum(validacao.validacaoLocal().provedorEsperado()),
                validacao.validacaoLocal().criadoEm(),
                validacao.validacaoLocal().expiraEm(),
                validacao.validacaoLocal().geradoEm(),
                validacao.validacaoOficial().executada(),
                validacao.validacaoOficial().resumo(),
                validacao.validacaoOficial().appRecognitionVerdict(),
                validacao.validacaoOficial().appLicensingVerdict(),
                validacao.validacaoOficial().deviceRecognitionVerdict(),
                validacao.validacaoLocal().chaveId());
    }

    /** Converte identidade federada para o contrato HTTP de sessão interna. */
    public static IdentidadeFederadaInternaApiResposta paraDto(final IdentidadeFederadaKeycloak identidade) {
        return new IdentidadeFederadaInternaApiResposta(
                identidade.provedor().getAliasApi(),
                identidade.identificadorExterno(),
                identidade.nomeUsuarioExterno());
    }

    private static String nomeEnum(final Enum<?> valor) {
        return valor == null ? null : valor.name();
    }

    /**
     * Converte a confirmação de registro na resposta REST.
     *
     * @param resultado token emitido pela aplicação
     * @return resposta serializável da API REST
     */
    public static ConfirmacaoRegistroResponse paraDto(final ConfirmacaoRegistroDispositivoResultado resultado) {
        return new ConfirmacaoRegistroResponse(
                resultado.tokenDispositivo(), resultado.tokenExpiraEm(), resultado.registroId(), resultado.emitidoEm());
    }

    /** @param requisicao corpo REST validado @return comando de exclusão independente do transporte */
    public static ExclusaoCadastroProdutoComando paraComando(final ExclusaoCadastroProdutoApiRequest requisicao) {
        return new ExclusaoCadastroProdutoComando(requisicao.produto(), requisicao.usuarioPublicoProduto(),
                requisicao.perfilProdutoId(), requisicao.dryRun(), requisicao.motivo(), requisicao.correlacaoId());
    }

    /** @param resultado plano ou execução calculado pela aplicação @return resposta serializável pela API REST */
    public static ExclusaoCadastroProdutoApiResposta paraDto(final ExclusaoCadastroProdutoResultado resultado) {
        return new ExclusaoCadastroProdutoApiResposta(resultado.correlacaoId(), resultado.dryRun(),
                new AlvosExclusaoCadastroProdutoApiResposta(resultado.alvosResolvidos().produto(),
                        resultado.alvosResolvidos().usuarioPublicoProduto(), resultado.alvosResolvidos().perfilProdutoId(),
                        resultado.alvosResolvidos().usuariosAutenticacaoIds(), resultado.alvosResolvidos().vinculosProdutoIds()),
                resultado.acoes().stream().map(item -> new ItemPlanoExclusaoCadastroProdutoApiResposta(
                        item.sistema(), item.tipo(), item.recurso(), item.quantidade())).toList(),
                resultado.preservados().stream().map(item -> new ItemPlanoExclusaoCadastroProdutoApiResposta(
                        item.sistema(), item.tipo(), item.recurso(), item.quantidade())).toList(),
                resultado.bloqueios().stream().map(item -> new BloqueioExclusaoCadastroProdutoApiResposta(
                        item.sistema(), item.codigo(), item.detalhe())).toList());
    }
}
