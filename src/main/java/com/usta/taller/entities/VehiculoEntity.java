package com.usta.taller.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@DynamicUpdate
@Table(name = "vehiculos")
public class VehiculoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vehiculo")
    private Long id;

    @Column(nullable = false, length = 7)
    @NotBlank
    @Pattern(regexp = "[A-Z]{3}-[0-9]{3}")
    private String placa;

    @Enumerated(EnumType.STRING)
    @Column(name = "color_placa", nullable = false, length = 10)
    @NotNull
    private ColorPlaca colorPlaca;

    @Column(name = "nombre_dueno", nullable = false, length = 60)
    @NotBlank
    @Size(max = 60)
    private String nombreDueno;

    @Column(name = "documento_dueno", nullable = false, length = 20)
    @NotBlank
    @Size(max = 20)
    private String documentoDueno;

    @Column(name = "telefono_dueno", nullable = false, length = 20)
    @NotBlank
    @Size(max = 20)
    private String telefonoDueno;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_modelo", nullable = false)
    @NotNull
    private ModeloEntity modelo;

    @Column(name = "estado_vehiculo", nullable = false)
    private boolean activo = true;

    public void actualizarDatos(String placa, ColorPlaca colorPlaca,
                                String nombreDueno, String documentoDueno, String telefonoDueno, ModeloEntity modelo) {
        this.placa = placa;
        this.colorPlaca = colorPlaca;
        this.nombreDueno = nombreDueno;
        this.documentoDueno = documentoDueno;
        this.telefonoDueno = telefonoDueno;
        this.modelo = modelo;
    }

    public void darDeBaja() {
        activo = false;
    }

    public Long getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }

    public ColorPlaca getColorPlaca() {
        return colorPlaca;
    }

    public String getNombreDueno() {
        return nombreDueno;
    }

    public String getDocumentoDueno() {
        return documentoDueno;
    }

    public String getTelefonoDueno() {
        return telefonoDueno;
    }

    public ModeloEntity getModelo() {
        return modelo;
    }

    public boolean isActivo() {
        return activo;
    }
}
