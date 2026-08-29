package com.example.estudiantes.config;

import com.example.estudiantes.repository.SesionTokenRepository;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SesionJwtValidator
        implements OAuth2TokenValidator<Jwt> {

    private final SesionTokenRepository
            sesionTokenRepository;

    public SesionJwtValidator(
            SesionTokenRepository sesionTokenRepository
    ) {
        this.sesionTokenRepository =
                sesionTokenRepository;
    }

    @Override
    public OAuth2TokenValidatorResult validate(
            Jwt jwt
    ) {
        String tokenId = jwt.getId();

        if (tokenId == null
                || tokenId.isBlank()) {

            return tokenInvalido(
                    "El JWT no tiene identificador de sesión."
            );
        }

        boolean sesionValida =
                sesionTokenRepository
                        .existsByTokenIdAndActivaTrueAndFechaExpiracionAfter(
                                tokenId,
                                Instant.now()
                        );

        if (!sesionValida) {

            return tokenInvalido(
                    "La sesión está cerrada, vencida o no existe."
            );
        }

        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult tokenInvalido(
            String mensaje
    ) {
        OAuth2Error error =
                new OAuth2Error(
                        "invalid_token",
                        mensaje,
                        null
                );

        return OAuth2TokenValidatorResult
                .failure(error);
    }
}