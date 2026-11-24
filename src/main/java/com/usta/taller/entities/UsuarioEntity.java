package com.usta.taller.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "usuarios")
public class UsuarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @Column(nullable = false, length = 60)
    @NotBlank
    @Size(max = 60)
    private String nombres;

    @Column(nullable = false, length = 60)
    @NotBlank
    @Size(max = 60)
    private String apellido;

    @Column(nullable = false, length = 20)
    @NotBlank
    @Size(max = 20)
    private String telefono;

    @Column(nullable = false, length = 100)
    @NotBlank
    @Email
    @Size(max = 100)
    private String gmail;

    @Column(nullable = false, length = 60)
    @NotBlank
    @Size(max = 60)
    private String clave;

    @Column(name = "estado_usuario", nullable = false)
    private boolean activo = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    @NotNull
    private RolEntity rol;

    public void actualizarDatos(String nombres, String apellido, String telefono, String gmail, RolEntity rol) {
        this.nombres = nombres;
        this.apellido = apellido;
        this.telefono = telefono;
        this.gmail = gmail;
        this.rol = rol;
    }

    public void actualizarClave(String hash) {
        clave = hash;
    }

    public void darDeBaja() {
        activo = false;
    }

    public Long getId() {
        return id;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellido() {
        return apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getGmail() {
        return gmail;
    }

    public boolean isActivo() {
        return activo;
    }

    public RolEntity getRol() {
        return rol;
    }
}
