package com.example.estudiantes.service;

import com.example.estudiantes.entity.Usuario;
import com.example.estudiantes.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService
        implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository
    ) {
        this.usuarioRepository =
                usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String correo
    ) throws UsernameNotFoundException {

        Usuario usuario =
                usuarioRepository
                        .findByCorreoIgnoreCase(correo)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Correo o contraseña incorrectos."
                                )
                        );

        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getPassword())
                .roles(usuario.getRol().name())
                .disabled(!usuario.isActivo())
                .build();
    }
}