package com.usta.taller.models.forms;

import com.usta.taller.entities.ModeloEntity;
import com.usta.taller.entities.RepuestoEntity;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record RepuestoForm(
        @NotBlank(message = "Escribe el nombre del repuesto.")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres.") String nombre,
        @Size(max = 255, message = "La descripción admite hasta 255 caracteres.") String descripcion,
        @NotNull(message = "Escribe el precio.")
        @Positive(message = "El precio debe ser mayor que cero.")
        @Digits(integer = 10, fraction = 2, message = "Usa hasta 10 enteros y 2 decimales.") BigDecimal precio,
        @NotBlank(message = "Escribe el EAN.")
        @Pattern(regexp = "[0-9]{13}", message = "El EAN debe tener exactamente 13 dígitos.") String ean,
        @NotNull(message = "Escribe el stock.")
        @PositiveOrZero(message = "El stock debe ser cero o mayor.") Integer stock,
        @Size(max = 200, message = "La referencia de la imagen admite hasta 200 caracteres.") String imagen,
        @NotEmpty(message = "Selecciona al menos un modelo compatible.")
        List<@NotNull Long> modeloIds) {

    public static RepuestoForm desde(RepuestoEntity repuesto) {
        return new RepuestoForm(repuesto.getNombre(), repuesto.getDescripcion(), repuesto.getPrecio(),
                repuesto.getEan(), repuesto.getStock(), repuesto.getImagen(),
                repuesto.getModelos().stream().map(ModeloEntity::getId).toList());
    }
}
