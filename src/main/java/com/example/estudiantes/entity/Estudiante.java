package com.example.estudiantes.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String apellido;
    private String correo;
    private Integer semestre;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "estudiante_cursos",
            joinColumns = @JoinColumn(
                    name = "estudiante_id"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "curso_id"
            )
    )
    private List<Curso> cursos =
            new ArrayList<>();

    public Estudiante() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Integer getSemestre() {
        return semestre;
    }

    public void setSemestre(Integer semestre) {
        this.semestre = semestre;
    }

    public List<Curso> getCursos() {
        return cursos;
    }

    public void setCursos(List<Curso> cursos) {
        this.cursos = cursos;
    }

    /*
     * Calcula las carreras del estudiante
     * mediante sus cursos seleccionados.
     *
     * No crea una columna en PostgreSQL.
     */
    @Transient
    public String getCarrera() {

        if (cursos == null || cursos.isEmpty()) {
            return "Sin carrera asignada";
        }

        return cursos.stream()
                .map(curso ->
                        curso.getCarrera().getNombre()
                )
                .distinct()
                .collect(
                        Collectors.joining(", ")
                );
    }
}