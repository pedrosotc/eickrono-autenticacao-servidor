package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialDeclarada;
import com.eickrono.api.identidade.aplicacao.modelo.TokenAppleDecodificado;
import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialNativaException;
import com.eickrono.api.identidade.adaptador.saida.http.CredencialSocialNativaHttpAdaptador;
import com.eickrono.api.identidade.infraestrutura.configuracao.CredenciaisSociaisNativasProperties;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.boot.web.client.RestTemplateBuilder;

class ValidadorCredencialSocialNativaServiceTest {

    private final CredenciaisSociaisNativasProperties properties = new CredenciaisSociaisNativasProperties(
            Duration.ofSeconds(5),
            new CredenciaisSociaisNativasProperties.Google(null),
            new CredenciaisSociaisNativasProperties.Apple(null, null, null)
    );
    private final ValidadorCredencialSocialNativaService service = new ValidadorCredencialSocialNativaService(
            new CredencialSocialNativaHttpAdaptador(new RestTemplateBuilder(), properties),
            properties
    );

    @Test
    void tokenAppleCopiaAsAudienciasEAsMantemImutaveis() {
        List<String> audiencias = new ArrayList<>(List.of("app.eickrono"));
        TokenAppleDecodificado token = new TokenAppleDecodificado("subject", "issuer", audiencias, "nonce", null);
        audiencias.add("outra-app");

        assertThat(token.audiences()).containsExactly("app.eickrono");
        assertThatThrownBy(() -> token.audiences().add("outra-app"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void propriedadesSociaisSaoLigadasEmConfiguracaoImutavel() {
        MapConfigurationPropertySource fonte = new MapConfigurationPropertySource(Map.of(
                "identidade.social.credenciais.timeout", "PT8S",
                "identidade.social.credenciais.google.user-info-url", "https://accounts.example/userinfo",
                "identidade.social.credenciais.apple.audiences[0]", "app.eickrono"
        ));

        CredenciaisSociaisNativasProperties ligadas = new Binder(fonte)
                .bind("identidade.social.credenciais", Bindable.of(CredenciaisSociaisNativasProperties.class))
                .get();

        assertThat(ligadas.getTimeout()).isEqualTo(Duration.ofSeconds(8));
        assertThat(ligadas.getGoogle().getUserInfoUrl()).isEqualTo("https://accounts.example/userinfo");
        assertThat(ligadas.getApple().getIssuer()).isEqualTo("https://appleid.apple.com");
        assertThat(ligadas.getApple().getAudiences()).containsExactly("app.eickrono");
    }

    @Test
    void rejeitaTokenSocialAusenteAntesDeConsultarProvedor() {
        CredencialSocialDeclarada declarada = new CredencialSocialDeclarada(
                "social.user",
                "Social User",
                "https://cdn.eickrono.store/avatar-social.png"
        );

        assertThatThrownBy(() -> service.validar("google", " ", declarada))
                .isInstanceOf(CredencialSocialNativaException.class)
                .satisfies(exception -> {
                    CredencialSocialNativaException credencialException =
                            (CredencialSocialNativaException) exception;
                    assertThat(credencialException.tipo())
                            .isEqualTo(CredencialSocialNativaException.Tipo.CREDENCIAL_INVALIDA);
                });
    }
}
