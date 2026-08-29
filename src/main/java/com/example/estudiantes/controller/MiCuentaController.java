package com.example.estudiantes.controller;

import com.example.estudiantes.entity.Estudiante;
import com.example.estudiantes.entity.Usuario;
import com.example.estudiantes.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MiCuentaController {

    private final UsuarioRepository usuarioRepository;

    public MiCuentaController(
            UsuarioRepository usuarioRepository
    ) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/mi-cuenta")
    public String mostrarMiCuenta(
            Authentication authentication,
            Model model
    ) {
        String correo = authentication.getName();

        Usuario usuario = usuarioRepository
                .findByCorreoIgnoreCase(correo)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado"
                        )
                );

        Estudiante estudiante = usuario.getEstudiante();

        if (estudiante == null) {
            return "redirect:/acceso-denegado";
        }

        model.addAttribute("estudiante", estudiante);

        return "mi-cuenta";
    }
}