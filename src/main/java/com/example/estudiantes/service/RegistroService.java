package com.example.estudiantes.service;

import com.example.estudiantes.entity.Estudiante;
import com.example.estudiantes.entity.Rol;
import com.example.estudiantes.entity.Usuario;
import com.example.estudiantes.repository.EstudianteRepository;
import com.example.estudiantes.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Locale;

@Service
public class RegistroService {

    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistroService(
            EstudianteRepository estudianteRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registrar(
            String nombre,
            String apellido,
            String correo,
            Integer semestre,
            String password,
            String confirmarPassword
    ) {
        String correoNormalizado = correo
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository
                .existsByCorreoIgnoreCase(correoNormalizado)
                || estudianteRepository
                .existsByCorreoIgnoreCase(correoNormalizado)) {

            throw new IllegalArgumentException(
                    "Ya existe una cuenta con este correo."
            );
        }

        if (semestre == null || semestre < 1 || semestre > 10) {
            throw new IllegalArgumentException(
                    "El semestre debe estar entre 1 y 10."
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener por lo menos 8 caracteres."
            );
        }

        if (!password.equals(confirmarPassword)) {
            throw new IllegalArgumentException(
                    "Las contraseñas no coinciden."
            );
        }

        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(nombre.trim());
        estudiante.setApellido(apellido.trim());
        estudiante.setCorreo(correoNormalizado);
        estudiante.setSemestre(semestre);
        estudiante.setCursos(new ArrayList<>());

        estudianteRepository.save(estudiante);

        Usuario usuario = new Usuario();
        usuario.setCorreo(correoNormalizado);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setActivo(true);
        usuario.setEstudiante(estudiante);

        usuarioRepository.save(usuario);
    }
}