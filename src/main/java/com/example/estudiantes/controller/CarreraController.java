package com.example.estudiantes.controller;

import com.example.estudiantes.entity.Carrera;
import com.example.estudiantes.repository.CarreraRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CarreraController {

    private final CarreraRepository carreraRepository;

    public CarreraController(CarreraRepository carreraRepository) {
        this.carreraRepository = carreraRepository;
    }

    @GetMapping("/carreras/eliminar/{id}")
    public String eliminarCarrera(@PathVariable Long id) {

        Carrera carrera = carreraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));

        carrera.setActivo(false);

        carreraRepository.save(carrera);

        return "redirect:/";
    }
}