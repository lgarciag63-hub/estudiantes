package com.example.estudiantes.repository;

import com.example.estudiantes.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    /*
     * Busca un usuario por correo
     * sin importar mayúsculas o minúsculas.
     */
    Optional<Usuario> findByCorreoIgnoreCase(
            String correo
    );

    /*
     * Verifica si un correo ya está registrado.
     */
    boolean existsByCorreoIgnoreCase(
            String correo
    );
}