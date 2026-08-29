package com.example.estudiantes.service;

import com.example.estudiantes.entity.Estudiante;
import com.example.estudiantes.repository.EstudianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository repository;
    private final CorreoService correoService;

    public EstudianteService(
            EstudianteRepository repository,
            CorreoService correoService
    ) {
        this.repository = repository;
        this.correoService = correoService;
    }

    public List<Estudiante> listar() {
        return repository.findAll();
    }

    @Transactional
    public void guardar(Estudiante estudiante) {

        // Primero guarda al estudiante y sus cursos
        Estudiante estudianteGuardado =
                repository.save(estudiante);

        // Después envía el correo
        correoService.enviarCorreoAsignacion(
                estudianteGuardado
        );
    }

    public Estudiante buscarPorId(Long id) {
        return repository.findById(id)
                .orElse(null);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}