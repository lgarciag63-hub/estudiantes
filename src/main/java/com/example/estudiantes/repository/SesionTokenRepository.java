package com.example.estudiantes.repository;

import com.example.estudiantes.entity.SesionToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface SesionTokenRepository
        extends JpaRepository<SesionToken, Long> {

    /*
     * Busca cualquier sesión utilizando
     * el identificador jti del JWT.
     */
    Optional<SesionToken> findByTokenId(
            String tokenId
    );

    /*
     * Busca solamente una sesión activa.
     */
    Optional<SesionToken> findByTokenIdAndActivaTrue(
            String tokenId
    );

    /*
     * Comprueba que la sesión exista,
     * esté activa y todavía no haya vencido.
     */
    boolean existsByTokenIdAndActivaTrueAndFechaExpiracionAfter(
            String tokenId,
            Instant fechaActual
    );
}