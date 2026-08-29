package com.example.estudiantes.service;

import com.example.estudiantes.entity.Carrera;
import com.example.estudiantes.repository.CarreraRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarreraService {

    private final CarreraRepository carreraRepository;

    public CarreraService(CarreraRepository carreraRepository) {
        this.carreraRepository = carreraRepository;
    }

    @Cacheable("carreras")
    public List<Carrera> obtenerCarreras() {
        System.out.println("Consultando carreras activas desde PostgreSQL...");
        return carreraRepository.findByActivoTrue();
    }

    // Borrado lógico
    public void eliminarCarrera(Long id) {
        Carrera carrera = carreraRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Carrera no encontrada"));

        carrera.setActivo(false);
        carreraRepository.save(carrera);
    }
}