package com.example.estudiantes.config;

import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {

    @Value("${app.jwt.cookie-name}")
    private String cookieName;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http.authorizeHttpRequests(
                autorizacion -> autorizacion

                        /*
                         * Rutas públicas.
                         */
                        .requestMatchers(
                                "/login",
                                "/error",
                                "/acceso-denegado",
                                "/favicon.ico",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        )
                        .permitAll()

                        /*
                         * Rutas exclusivas del administrador.
                         */
                        .requestMatchers(
                                "/",
                                "/nuevo",
                                "/guardar",
                                "/editar/**",
                                "/eliminar/**",
                                "/carreras/**"
                        )
                        .hasRole("ADMIN")

                        /*
                         * Rutas exclusivas del estudiante.
                         */
                        .requestMatchers(
                                "/mi-cuenta",
                                "/mi-cuenta/**"
                        )
                        .hasRole("ESTUDIANTE")

                        /*
                         * Cualquier otra página exige login.
                         */
                        .anyRequest()
                        .authenticated()
        );

        /*
         * Indica que el JWT se utilizará
         * para autenticar cada solicitud.
         */
        http.oauth2ResourceServer(
                oauth -> oauth

                        .bearerTokenResolver(
                                bearerTokenResolver()
                        )

                        .jwt(
                                jwt -> jwt
                                        .jwtAuthenticationConverter(
                                                jwtAuthenticationConverter()
                                        )
                        )

                        .authenticationEntryPoint(
                                (request,
                                 response,
                                 error) ->

                                        response.sendRedirect(
                                                "/login"
                                        )
                        )
        );

        /*
         * No usamos HttpSession.
         * La sesión se controla con JWT
         * y la tabla sesiones_token.
         */
        http.sessionManagement(
                sesiones -> sesiones
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
        );

        /*
         * Protección contra peticiones falsas.
         */
        http.csrf(
                csrf -> csrf
                        .csrfTokenRepository(
                                CookieCsrfTokenRepository
                                        .withHttpOnlyFalse()
                        )
        );

        /*
         * El login y logout serán controlados
         * por nuestros propios controladores.
         */
        http.formLogin(
                formulario -> formulario.disable()
        );

        http.httpBasic(
                basic -> basic.disable()
        );

        http.logout(
                logout -> logout.disable()
        );

        /*
         * Si un usuario intenta entrar a una
         * ruta que no corresponde a su rol.
         */
        http.exceptionHandling(
                errores -> errores
                        .accessDeniedHandler(
                                (request,
                                 response,
                                 error) ->

                                        response.sendRedirect(
                                                "/acceso-denegado"
                                        )
                        )
        );

        return http.build();
    }

    /*
     * Busca el JWT dentro de la cookie AUTH_TOKEN.
     */
    @Bean
    public BearerTokenResolver bearerTokenResolver() {

        return request -> {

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
        };
    }

    /*
     * Convierte el claim rol del JWT
     * en ROLE_ADMIN o ROLE_ESTUDIANTE.
     */
    @Bean
    public JwtAuthenticationConverter
    jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter
                rolesConverter =
                new JwtGrantedAuthoritiesConverter();

        rolesConverter.setAuthoritiesClaimName(
                "rol"
        );

        rolesConverter.setAuthorityPrefix(
                "ROLE_"
        );

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                rolesConverter
        );

        return converter;
    }
}