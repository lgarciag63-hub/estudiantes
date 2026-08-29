package com.example.estudiantes.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "sesiones_token",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_sesion_token_id",
                        columnNames = "token_id"
                )
        }
)
public class SesionToken {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private Long id;

    /*
     * Identificador único incluido dentro del JWT.
     * También se conoce como jti.
     */
    @Column(
            name = "token_id",
            nullable = false,
            length = 100
    )
    private String tokenId;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "usuario_id",
            nullable = false
    )
    private Usuario usuario;

    @Column(
            name = "fecha_inicio",
            nullable = false
    )
    private Instant fechaInicio;

    @Column(
            name = "fecha_expiracion",
            nullable = false
    )
    private Instant fechaExpiracion;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(name = "fecha_cierre")
    private Instant fechaCierre;

    public SesionToken() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Instant getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(
            Instant fechaInicio
    ) {
        this.fechaInicio = fechaInicio;
    }

    public Instant getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(
            Instant fechaExpiracion
    ) {
        this.fechaExpiracion =
                fechaExpiracion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public Instant getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(
            Instant fechaCierre
    ) {
        this.fechaCierre = fechaCierre;
    }
}