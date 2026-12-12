package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.TokenDispositivoRepositorioPortaSaida;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class TokenDispositivoJpaAdaptador implements TokenDispositivoRepositorioPortaSaida {

    private final TokenDispositivoJpaRepositorio jpaRepositorio;
    private final RegistroDispositivoJpaRepositorio registroRepositorio;
    private final DispositivoIdentidadeJpaRepositorio dispositivoRepositorio;

    public TokenDispositivoJpaAdaptador(TokenDispositivoJpaRepositorio jpaRepositorio,
                                        RegistroDispositivoJpaRepositorio registroRepositorio,
                                        DispositivoIdentidadeJpaRepositorio dispositivoRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
        this.registroRepositorio = registroRepositorio;
        this.dispositivoRepositorio = dispositivoRepositorio;
    }

    @Override
    @Transactional
    public TokenDispositivo save(TokenDispositivo token) {
        RegistroDispositivoJpa registro = registroRepositorio.getReferenceById(token.getRegistro().getId());
        DispositivoIdentidadeJpa dispositivo = token.getDispositivo()
                .map(modelo -> dispositivoRepositorio.getReferenceById(modelo.getId()))
                .orElse(null);
        TokenDispositivoJpa entidade = jpaRepositorio.findById(token.getId())
                .map(existente -> {
                    existente.atualizar(token, registro, dispositivo);
                    return existente;
                })
                .orElseGet(() -> new TokenDispositivoJpa(token, registro, dispositivo));
        return jpaRepositorio.save(entidade).paraDominio();
    }

    @Override
    public List<TokenDispositivo> findByUsuarioSubAndStatus(String usuarioSub, StatusTokenDispositivo status) {
        return jpaRepositorio.findByUsuarioSubAndStatus(usuarioSub, status).stream()
                .map(TokenDispositivoJpa::paraDominio)
                .toList();
    }

    @Override
    public Optional<TokenDispositivo> findByUsuarioSubAndTokenHash(String usuarioSub, String tokenHash) {
        return jpaRepositorio.findByUsuarioSubAndTokenHash(usuarioSub, tokenHash)
                .map(TokenDispositivoJpa::paraDominio);
    }

    @Override
    public Optional<TokenDispositivo> findByUsuarioSubAndTokenHashAndStatus(
            String usuarioSub, String tokenHash, StatusTokenDispositivo status) {
        return jpaRepositorio.findByUsuarioSubAndTokenHashAndStatus(usuarioSub, tokenHash, status)
                .map(TokenDispositivoJpa::paraDominio);
    }

    @Override
    public Optional<TokenDispositivo> findByTokenHash(String tokenHash) {
        return jpaRepositorio.findByTokenHash(tokenHash).map(TokenDispositivoJpa::paraDominio);
    }
}
