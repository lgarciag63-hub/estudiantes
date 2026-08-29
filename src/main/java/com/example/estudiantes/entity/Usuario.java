package com.example.estudiantes.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "usuarios_login",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_usuario_correo",
                        columnNames = "correo"
                )
        }
)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            nullable = false,
            length = 150
    )
    private String correo;

    /*
     * La contraseña se guarda cifrada con BCrypt.
     */
    @Column(
            nullable = false,
            length = 255
    )
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private Rol rol;

    @Column(nullable = false)
    private boolean activo = true;

    /*
     * Para el administrador será null.
     * Para un estudiante apuntará hacia
     * su registro en la tabla estudiantes.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "estudiante_id",
            unique = true
    )
    private Estudiante estudiante;

    public Usuario() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }
}