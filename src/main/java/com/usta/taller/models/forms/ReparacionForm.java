package com.usta.taller.models.forms;

import com.usta.taller.entities.ReparacionEntity;
import com.usta.taller.entities.TipoReparacion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ReparacionForm(
        @NotNull(message = "Selecciona la fecha.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
        @NotNull(message = "Selecciona el tipo de reparación.") TipoReparacion tipo,
        @Size(max = 255, message = "Las observaciones admiten hasta 255 caracteres.") String observaciones,
        @NotNull(message = "Selecciona un vehículo.") Long vehiculoId,
        Long mecanicoId) {

    public static ReparacionForm desde(ReparacionEntity reparacion) {
        return new ReparacionForm(reparacion.getFecha(), reparacion.getTipo(), reparacion.getObservaciones(),
                reparacion.getVehiculo().getId(), reparacion.getMecanico().getId());
    }
}
