package com.example.estudiantes.controller;

import com.example.estudiantes.entity.Curso;
import com.example.estudiantes.entity.Estudiante;
import com.example.estudiantes.service.CarreraService;
import com.example.estudiantes.service.CursoService;
import com.example.estudiantes.service.EstudianteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class EstudianteController {

    private final EstudianteService estudianteService;
    private final CarreraService carreraService;
    private final CursoService cursoService;

    public EstudianteController(
            EstudianteService estudianteService,
            CarreraService carreraService,
            CursoService cursoService
    ) {
        this.estudianteService = estudianteService;
        this.carreraService = carreraService;
        this.cursoService = cursoService;
    }

    @GetMapping("/")
    public String listarEstudiantes(Model model) {

        model.addAttribute(
                "estudiantes",
                estudianteService.listar()
        );

        return "index";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {

        model.addAttribute(
                "estudiante",
                new Estudiante()
        );

        model.addAttribute(
                "carreras",
                carreraService.obtenerCarreras()
        );

        model.addAttribute(
                "cursosSeleccionados",
                Collections.emptyList()
        );

        return "formulario";
    }

    /*
     * Devuelve los cursos de una carrera.
     * Los cursos se obtienen desde la caché.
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

    @PostMapping("/guardar")
    public String guardarEstudiante(
            @ModelAttribute Estudiante estudiante,
            @RequestParam(
                    value = "cursoIds",
                    required = false
            ) List<Long> cursoIds,
            Model model
    ) {

        /*
         * Validar que el semestre esté entre 1 y 10.
         */
        if (estudiante.getSemestre() == null
                || estudiante.getSemestre() < 1
                || estudiante.getSemestre() > 10) {

            cargarFormularioConError(
                    model,
                    estudiante,
                    cursoIds == null
                            ? Collections.emptyList()
                            : cursoIds,
                    "Debe seleccionar un semestre entre 1 y 10."
            );

            return "formulario";
        }

        /*
         * Debe seleccionar al menos un curso.
         */
        if (cursoIds == null || cursoIds.isEmpty()) {

            cargarFormularioConError(
                    model,
                    estudiante,
                    Collections.emptyList(),
                    "Debe seleccionar por lo menos un curso."
            );

            return "formulario";
        }

        /*
         * Quitar posibles ID repetidos.
         */
        Set<Long> idsSeleccionados =
                new HashSet<>(cursoIds);

        /*
         * Buscar los cursos dentro de la caché.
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
         * Verificar que todos los cursos existan
         * y estén activos.
         */
        if (cursosSeleccionados.size()
                != idsSeleccionados.size()) {

            cargarFormularioConError(
                    model,
                    estudiante,
                    new ArrayList<>(idsSeleccionados),
                    "Uno de los cursos seleccionados "
                            + "no existe o está inactivo."
            );

            return "formulario";
        }

        /*
         * Contar los cursos seleccionados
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

        /*
         * Verificar que ninguna carrera tenga
         * más de tres cursos seleccionados.
         */
        boolean superaElLimite =
                cantidadPorCarrera.values()
                        .stream()
                        .anyMatch(cantidad ->
                                cantidad > 3
                        );

        if (superaElLimite) {

            cargarFormularioConError(
                    model,
                    estudiante,
                    new ArrayList<>(idsSeleccionados),
                    "Solo puede seleccionar un máximo "
                            + "de 3 cursos por carrera."
            );

            return "formulario";
        }

        /*
         * Asignar los cursos al estudiante.
         */
        estudiante.setCursos(
                new ArrayList<>(cursosSeleccionados)
        );

        /*
         * Guardar y enviar el correo.
         */
        estudianteService.guardar(estudiante);

        return "redirect:/";
    }

    @GetMapping("/editar/{id}")
    public String editarEstudiante(
            @PathVariable Long id,
            Model model
    ) {

        Estudiante estudiante =
                estudianteService.buscarPorId(id);

        List<Long> cursosSeleccionados =
                estudiante.getCursos()
                        .stream()
                        .map(Curso::getId)
                        .toList();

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
                cursosSeleccionados
        );

        return "formulario";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarEstudiante(
            @PathVariable Long id
    ) {

        estudianteService.eliminar(id);

        return "redirect:/";
    }

    private void cargarFormularioConError(
            Model model,
            Estudiante estudiante,
            List<Long> cursosSeleccionados,
            String mensaje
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
                cursosSeleccionados
        );

        model.addAttribute(
                "error",
                mensaje
        );
    }
}