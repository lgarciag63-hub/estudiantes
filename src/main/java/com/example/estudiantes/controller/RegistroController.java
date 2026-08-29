package com.example.estudiantes.controller;

import com.example.estudiantes.service.RegistroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(
            RegistroService registroService
    ) {
        this.registroService = registroService;
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(
            @RequestParam String nombre,
            @RequestParam String apellido,
            @RequestParam String correo,
            @RequestParam Integer semestre,
            @RequestParam String password,
            @RequestParam String confirmarPassword,
            Model model
    ) {
        try {
            registroService.registrar(
                    nombre,
                    apellido,
                    correo,
                    semestre,
                    password,
                    confirmarPassword
            );

            return "redirect:/login?registro";

        } catch (IllegalArgumentException exception) {
            model.addAttribute(
                    "error",
                    exception.getMessage()
            );

            return "registro";
        }
    }
}
