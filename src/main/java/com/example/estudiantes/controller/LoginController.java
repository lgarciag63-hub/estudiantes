package com.example.estudiantes.controller;

import com.example.estudiantes.entity.Rol;
import com.example.estudiantes.entity.Usuario;
import com.example.estudiantes.repository.UsuarioRepository;
import com.example.estudiantes.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;

@Controller
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public LoginController(
            AuthenticationManager authenticationManager,
            UsuarioRepository usuarioRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    /*
     * Muestra el formulario para iniciar sesión.
     */
    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    /*
     * Comprueba el correo y la contraseña.
     * Si son correctos, crea el JWT y lo guarda
     * dentro de una cookie HttpOnly.
     */
    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam String correo,
            @RequestParam String password,
            HttpServletResponse response
    ) {
        try {
            String correoNormalizado = correo
                    .trim()
                    .toLowerCase(Locale.ROOT);

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            correoNormalizado,
                            password
                    )
            );

            Usuario usuario = usuarioRepository
                    .findByCorreoIgnoreCase(correoNormalizado)
                    .orElseThrow();

            String token = jwtService.generarToken(usuario);

            response.addHeader(
                    HttpHeaders.SET_COOKIE,
                    jwtService.crearCookie(token).toString()
            );

            if (usuario.getRol() == Rol.ADMIN) {
                return "redirect:/";
            }

            return "redirect:/mi-cuenta";

        } catch (AuthenticationException exception) {
            return "redirect:/login?error";
        }
    }

    /*
     * Cierra la sesión en la base de datos
     * y elimina la cookie que contiene el JWT.
     */
    @PostMapping("/logout")
    public String cerrarSesion(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String token = jwtService.obtenerToken(request);

        if (token != null && !token.isBlank()) {
            jwtService.cerrarSesion(token);
        }

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                jwtService.eliminarCookie().toString()
        );

        return "redirect:/login?logout";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}

