// Define o pacote que concentra a verificação arquitetural da API de identidade.
package com.eickrono.api.identidade.arquitetura;

// Importa o perfil arquitetural configurado para a adoção gradual deste módulo.
import com.eickrono.arquitetura.api.PerfilArquitetura;

// Importa a classe-base que executa as regras corporativas com ArchUnit e JUnit.
import com.eickrono.arquitetura.junit.TesteArquiteturaEickrono;

/**
 * Verifica a arquitetura do módulo de autenticação conforme a política Eickrono.
 *
 * <p>O perfil {@link PerfilArquitetura#STRICT} aplica integralmente as 63
 * regras corporativas de Clean Architecture, Ports and Adapters e rigor
 * estrutural ao código de produção deste módulo.</p>
 */
public final class ArquiteturaTest extends TesteArquiteturaEickrono {

    /**
     * Informa o pacote-raiz {@link String} do código de produção analisado.
     *
     * @return namespace {@code com.eickrono.api.identidade} do módulo de
     *         autenticação.
     */
    @Override
    protected String pacoteBase() {

        // Delimita as classes de produção importadas pela política arquitetural.
        return "com.eickrono.api.identidade";
    }

    /**
     * Seleciona o perfil {@link PerfilArquitetura#STRICT} para este módulo.
     *
     * @return perfil STRICT, que executa as 63 regras arquiteturais corporativas.
     */
    @Override
    protected PerfilArquitetura perfil() {

        // Exige a política corporativa completa neste módulo de produção.
        return PerfilArquitetura.STRICT;
    }
}
