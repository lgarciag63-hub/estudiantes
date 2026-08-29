package com.example.estudiantes.service;

import com.example.estudiantes.entity.Curso;
import com.example.estudiantes.repository.CursoRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @Cacheable(value = "cursosPorCarrera", key = "#carreraId")
    public List<Curso> obtenerCursosPorCarrera(Long carreraId) {

        System.out.println(
                "Consultando cursos de la carrera "
                        + carreraId
                        + " desde PostgreSQL..."
        );

        return cursoRepository.findByCarreraIdAndActivoTrue(carreraId);
    }
}