package com.example.estudiantes.config;

import com.example.estudiantes.entity.Rol;
import com.example.estudiantes.entity.Usuario;
import com.example.estudiantes.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Configuration
public class DatosInicialesConfig {

    @Bean
    public CommandLineRunner crearAdministradorInicial(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.correo}") String correoAdministrador,
            @Value("${app.admin.password}") String passwordAdministrador
    ) {
        return args -> {

            String correoNormalizado = correoAdministrador
                    .trim()
                    .toLowerCase(Locale.ROOT);

            /*
             * Solamente crea el administrador si todavía
             * no existe un usuario con este correo.
             */
            if (!usuarioRepository
                    .existsByCorreoIgnoreCase(correoNormalizado)) {

                Usuario administrador = new Usuario();

                administrador.setCorreo(correoNormalizado);

                /*
                 * BCrypt convierte la contraseña en un código
                 * seguro antes de guardarla en PostgreSQL.
                 */
                administrador.setPassword(
                        passwordEncoder.encode(passwordAdministrador)
                );

                administrador.setRol(Rol.ADMIN);
                administrador.setActivo(true);
                administrador.setEstudiante(null);

                usuarioRepository.save(administrador);

                System.out.println(
                        "Administrador inicial creado: "
                                + correoNormalizado
                );

            } else {
                System.out.println(
                        "El administrador ya existe: "
                                + correoNormalizado
                );
            }
        };
    }
}