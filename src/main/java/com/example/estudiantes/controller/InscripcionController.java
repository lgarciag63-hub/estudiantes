package com.example.estudiantes.controller;

import com.example.estudiantes.entity.Curso;
import com.example.estudiantes.entity.Estudiante;
import com.example.estudiantes.entity.Usuario;
import com.example.estudiantes.repository.EstudianteRepository;
import com.example.estudiantes.repository.UsuarioRepository;
import com.example.estudiantes.service.CarreraService;
import com.example.estudiantes.service.CorreoInscripcionService;
import com.example.estudiantes.service.CursoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/mi-cuenta/inscripcion")
public class InscripcionController {

    private final UsuarioRepository usuarioRepository;
    private final EstudianteRepository estudianteRepository;
    private final CarreraService carreraService;
    private final CursoService cursoService;
    private final CorreoInscripcionService correoInscripcionService;

    public InscripcionController(
            UsuarioRepository usuarioRepository,
            EstudianteRepository estudianteRepository,
            CarreraService carreraService,
            CursoService cursoService,
            CorreoInscripcionService correoInscripcionService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.estudianteRepository = estudianteRepository;
        this.carreraService = carreraService;
        this.cursoService = cursoService;
        this.correoInscripcionService =
                correoInscripcionService;
    }

    /*
     * Muestra la pantalla para seleccionar cursos.
     */
    @GetMapping
    public String mostrarInscripcion(
            Authentication authentication,
            Model model
    ) {
        Estudiante estudiante =
                obtenerEstudiante(authentication);

        cargarPagina(
                model,
                estudiante,
                null
        );

        return "inscripcion";
    }

    /*
     * Devuelve los cursos de una carrera.
     * CursoService los obtiene desde la caché.
     */
    @GetMapping("/carreras/{carreraId}/cursos")
    @ResponseBody
    public List<Map<String, Object>> obtenerCursos(
            @PathVariable Long carreraId
    ) {
        return cursoService
                .obtenerCursosPorCarrera(carreraId)
                .stream()
                .map(curso -> {
                    Map<String, Object> resultado =
                            new HashMap<>();

                    resultado.put(
                            "id",
                            curso.getId()
                    );

                    resultado.put(
                            "nombre",
                            curso.getNombre()
                    );

                    return resultado;
                })
                .toList();
    }

    /*
     * Guarda los cursos elegidos por el estudiante.
     */
    @PostMapping
    public String guardarInscripcion(
            @RequestParam(
                    value = "cursoIds",
                    required = false
            ) List<Long> cursoIds,
            Authentication authentication,
            Model model
    ) {
        Estudiante estudiante =
                obtenerEstudiante(authentication);

        /*
         * Debe seleccionar por lo menos un curso.
         */
        if (cursoIds == null || cursoIds.isEmpty()) {
            cargarPagina(
                    model,
                    estudiante,
                    "Debe seleccionar por lo menos un curso."
            );

            return "inscripcion";
        }

        /*
         * El HashSet elimina identificadores repetidos.
         */
        Set<Long> idsSeleccionados =
                new HashSet<>(cursoIds);

        /*
         * Busca los cursos dentro de las carreras
         * y cursos cargados en caché.
         */
        List<Curso> cursosSeleccionados =
                carreraService.obtenerCarreras()
                        .stream()
                        .flatMap(carrera ->
                                cursoService
                                        .obtenerCursosPorCarrera(
                                                carrera.getId()
                                        )
                                        .stream()
                        )
                        .filter(curso ->
                                idsSeleccionados.contains(
                                        curso.getId()
                                )
                        )
                        .toList();

        /*
         * Comprueba que ningún ID haya sido modificado
         * manualmente desde el navegador.
         */
        if (cursosSeleccionados.size()
                != idsSeleccionados.size()) {

            cargarPagina(
                    model,
                    estudiante,
                    "Uno de los cursos seleccionados "
                            + "no existe o está inactivo."
            );

            return "inscripcion";
        }

        /*
         * Cuenta cuántos cursos eligió
         * en cada carrera.
         */
        Map<Long, Long> cantidadPorCarrera =
                cursosSeleccionados.stream()
                        .collect(
                                Collectors.groupingBy(
                                        curso ->
                                                curso.getCarrera()
                                                        .getId(),
                                        Collectors.counting()
                                )
                        );

        boolean superaLimite =
                cantidadPorCarrera.values()
                        .stream()
                        .anyMatch(cantidad -> cantidad > 3);

        if (superaLimite) {
            cargarPagina(
                    model,
                    estudiante,
                    "Solo puede seleccionar un máximo "
                            + "de 3 cursos por carrera."
            );

            return "inscripcion";
        }

        /*
         * Guarda las relaciones en estudiante_cursos.
         */
        estudiante.setCursos(
                new ArrayList<>(cursosSeleccionados)
        );

        estudianteRepository.save(estudiante);

        /*
         * Envía el correo con la tabla de cursos.
         * Si el correo falla, la inscripción permanece guardada.
         */
        try {
            correoInscripcionService
                    .enviarConfirmacion(estudiante);

        } catch (Exception exception) {
            exception.printStackTrace();

            return "redirect:/mi-cuenta"
                    + "?inscripcion"
                    + "&correoError";
        }

        return "redirect:/mi-cuenta?inscripcion";
    }

    /*
     * Obtiene al estudiante correspondiente
     * al correo almacenado dentro del JWT.
     */
    private Estudiante obtenerEstudiante(
            Authentication authentication
    ) {
        Usuario usuario = usuarioRepository
                .findByCorreoIgnoreCase(
                        authentication.getName()
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado."
                        )
                );

        if (usuario.getEstudiante() == null) {
            throw new RuntimeException(
                    "El usuario no tiene estudiante asignado."
            );
        }

        return usuario.getEstudiante();
    }

    private void cargarPagina(
            Model model,
            Estudiante estudiante,
            String error
    ) {
        model.addAttribute(
                "estudiante",
                estudiante
        );

        model.addAttribute(
                "carreras",
                carreraService.obtenerCarreras()
        );

        model.addAttribute(
                "cursosSeleccionados",
                estudiante.getCursos()
        );

        model.addAttribute(
                "error",
                error
        );
    }
}