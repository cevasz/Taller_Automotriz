package com.usta.taller.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@DynamicUpdate
@Table(name = "modelos")
public class ModeloEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_modelo")
    private Long id;

    @NotBlank(message = "Escribe el nombre del modelo.")
    @Size(max = 60, message = "El nombre admite hasta 60 caracteres.")
    @Column(name = "nombre_modelo", nullable = false, length = 60)
    private String nombre;

    @NotBlank(message = "Escribe la marca.")
    @Size(max = 60, message = "La marca admite hasta 60 caracteres.")
    @Column(nullable = false, length = 60)
    private String marca;

    @Column(name = "estado_modelo", nullable = false)
    private boolean activo = true;

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public boolean isActivo() {
        return activo;
    }

    public void darDeBaja() {
        activo = false;
    }
}
