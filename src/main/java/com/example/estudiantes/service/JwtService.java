package com.example.estudiantes.service;

import com.example.estudiantes.entity.SesionToken;
import com.example.estudiantes.entity.Usuario;
import com.example.estudiantes.repository.SesionTokenRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    private final SesionTokenRepository
            sesionTokenRepository;

    @Value("${app.jwt.expiration-minutes}")
    private long expirationMinutes;

    @Value("${app.jwt.cookie-name}")
    private String cookieName;

    public JwtService(
            JwtEncoder jwtEncoder,
            JwtDecoder jwtDecoder,
            SesionTokenRepository sesionTokenRepository
    ) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.sesionTokenRepository =
                sesionTokenRepository;
    }

    /*
     * Genera el JWT y registra la sesión
     * en PostgreSQL.
     */
    @Transactional
    public String generarToken(
            Usuario usuario
    ) {
        Instant fechaInicio =
                Instant.now();

        Instant fechaExpiracion =
                fechaInicio.plus(
                        Duration.ofMinutes(
                                expirationMinutes
                        )
                );

        String tokenId =
                UUID.randomUUID().toString();

        SesionToken sesion =
                new SesionToken();

        sesion.setTokenId(tokenId);
        sesion.setUsuario(usuario);
        sesion.setFechaInicio(fechaInicio);
        sesion.setFechaExpiracion(
                fechaExpiracion
        );
        sesion.setActiva(true);

        sesionTokenRepository.save(sesion);

        /*
         * Información que viajará dentro del JWT.
         */
        JwtClaimsSet claims =
                JwtClaimsSet.builder()
                        .issuer(
                                "sistema-estudiantes"
                        )
                        .subject(
                                usuario.getCorreo()
                        )
                        .issuedAt(fechaInicio)
                        .expiresAt(
                                fechaExpiracion
                        )
                        .id(tokenId)
                        .claim(
                                "usuarioId",
                                usuario.getId()
                        )
                        .claim(
                                "rol",
                                usuario.getRol().name()
                        )
                        .build();

        JwsHeader header =
                JwsHeader
                        .with(
                                MacAlgorithm.HS256
                        )
                        .type("JWT")
                        .build();

        Jwt jwt =
                jwtEncoder.encode(
                        JwtEncoderParameters.from(
                                header,
                                claims
                        )
                );

        return jwt.getTokenValue();
    }

    /*
     * Crea la cookie protegida que contendrá
     * el JWT en el navegador.
     */
    public ResponseCookie crearCookie(
            String token
    ) {
        return ResponseCookie
                .from(cookieName, token)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(
                        Duration.ofMinutes(
                                expirationMinutes
                        )
                )
                .build();
    }

    /*
     * Crea una cookie vencida para eliminar
     * el JWT del navegador.
     */
    public ResponseCookie eliminarCookie() {

        return ResponseCookie
                .from(cookieName, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
    }

    /*
     * Obtiene el JWT de las cookies
     * enviadas por el navegador.
     */
    public String obtenerToken(
            HttpServletRequest request
    ) {
        Cookie[] cookies =
                request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {

            if (
                    cookieName.equals(
                            cookie.getName()
                    )
            ) {
                return cookie.getValue();
            }
        }

        return null;
    }

    /*
     * Verifica si el token está registrado,
     * activo y todavía no ha vencido.
     */
    public boolean sesionActiva(
            String tokenId
    ) {
        return sesionTokenRepository
                .existsByTokenIdAndActivaTrueAndFechaExpiracionAfter(
                        tokenId,
                        Instant.now()
                );
    }

    /*
     * Desactiva la sesión al cerrar sesión.
     */
    @Transactional
    public void cerrarSesion(
            String token
    ) {
        if (token == null
                || token.isBlank()) {

            return;
        }

        try {
            Jwt jwt =
                    jwtDecoder.decode(token);

            String tokenId =
                    jwt.getId();

            sesionTokenRepository
                    .findByTokenId(tokenId)
                    .ifPresent(sesion -> {

                        sesion.setActiva(false);
                        sesion.setFechaCierre(
                                Instant.now()
                        );

                        sesionTokenRepository
                                .save(sesion);
                    });

        } catch (JwtException error) {

            /*
             * Si el JWT ya venció o está dañado,
             * la cookie se eliminará de todos modos.
             */
            System.out.println(
                    "El token ya no era válido."
            );
        }
    }

    public String getCookieName() {
        return cookieName;
    }
}