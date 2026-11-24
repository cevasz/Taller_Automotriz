package com.usta.taller.models.forms;

import com.usta.taller.entities.ColorPlaca;
import com.usta.taller.entities.VehiculoEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VehiculoForm(
        @NotBlank(message = "Escribe la placa.")
        String placa,
        @NotNull(message = "Selecciona el color de la placa.") ColorPlaca colorPlaca,
        @NotBlank(message = "Escribe el nombre del dueño.")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres.") String nombreDueno,
        @NotBlank(message = "Escribe el documento del dueño.")
        @Size(max = 20, message = "El documento admite hasta 20 caracteres.") String documentoDueno,
        @NotBlank(message = "Escribe el teléfono del dueño.")
        @Size(max = 20, message = "El teléfono admite hasta 20 caracteres.") String telefonoDueno,
        @NotNull(message = "Selecciona un modelo.") Long modeloId) {

    public static VehiculoForm desde(VehiculoEntity vehiculo) {
        return new VehiculoForm(vehiculo.getPlaca(), vehiculo.getColorPlaca(), vehiculo.getNombreDueno(),
                vehiculo.getDocumentoDueno(), vehiculo.getTelefonoDueno(), vehiculo.getModelo().getId());
    }
}
