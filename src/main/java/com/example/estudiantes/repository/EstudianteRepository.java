package com.example.estudiantes.repository;

import com.example.estudiantes.entity.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstudianteRepository
        extends JpaRepository<Estudiante, Long> {

    boolean existsByCorreoIgnoreCase(String correo);
}