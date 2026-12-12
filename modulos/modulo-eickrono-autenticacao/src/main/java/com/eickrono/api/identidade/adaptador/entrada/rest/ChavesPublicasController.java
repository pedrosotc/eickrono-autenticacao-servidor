package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.porta.entrada.ObterChavesPublicasPortaEntrada;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints para expor as chaves públicas consumidas do Keycloak.
 */
@RestController
@RequestMapping("/.well-known")
public class ChavesPublicasController {

    private final ObterChavesPublicasPortaEntrada obterChavesPublicas;

    public ChavesPublicasController(ObterChavesPublicasPortaEntrada obterChavesPublicas) {
        this.obterChavesPublicas = obterChavesPublicas;
    }

    @GetMapping(value = "/chaves-publicas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> obterChavesPublicas() {
        return ResponseEntity.ok(obterChavesPublicas.obterChavesPublicas());
    }
}
