package com.example.estudiantes.repository;

import com.example.estudiantes.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    // Busca los tres cursos activos de una carrera
    List<Curso> findByCarreraIdAndActivoTrue(Long carreraId);
}