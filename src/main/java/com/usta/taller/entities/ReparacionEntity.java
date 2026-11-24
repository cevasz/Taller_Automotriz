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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "reparaciones")
public class ReparacionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reparacion")
    private Long id;

    @Column(name = "fecha_reparacion", nullable = false)
    @NotNull
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_reparacion", nullable = false, length = 30)
    @NotNull
    private TipoReparacion tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_reparacion", nullable = false, length = 15)
    @NotNull
    private EstadoReparacion estado = EstadoReparacion.EN_PROCESO;

    @Column(length = 255)
    @Size(max = 255)
    private String observaciones;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_vehiculo", nullable = false)
    @NotNull
    private VehiculoEntity vehiculo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_mecanico", nullable = false)
    @NotNull
    private UsuarioEntity mecanico;

    public void actualizarDatos(LocalDate fecha, TipoReparacion tipo, String observaciones,
                                VehiculoEntity vehiculo, UsuarioEntity mecanico) {
        this.fecha = fecha;
        this.tipo = tipo;
        this.observaciones = observaciones;
        this.vehiculo = vehiculo;
        this.mecanico = mecanico;
    }

    public void cambiarEstado(EstadoReparacion estado) {
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public TipoReparacion getTipo() {
        return tipo;
    }

    public EstadoReparacion getEstado() {
        return estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public VehiculoEntity getVehiculo() {
        return vehiculo;
    }

    public UsuarioEntity getMecanico() {
        return mecanico;
    }
}
