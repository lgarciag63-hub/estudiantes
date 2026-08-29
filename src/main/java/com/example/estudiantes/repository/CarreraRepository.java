package com.example.estudiantes.repository;

import com.example.estudiantes.entity.Carrera;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarreraRepository extends JpaRepository<Carrera, Long> {

    // Obtiene solamente las carreras activas
    List<Carrera> findByActivoTrue();

    // Busca una carrera activa por su nombre
    Optional<Carrera> findFirstByNombreAndActivoTrue(String nombre);
}