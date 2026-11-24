package com.usta.taller.models.forms;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record InventarioForm(
        @NotNull(message = "Escribe el precio.")
        @Positive(message = "El precio debe ser mayor que cero.")
        @Digits(integer = 10, fraction = 2, message = "Usa hasta 10 enteros y 2 decimales.") BigDecimal precio,
        @NotNull(message = "Escribe el stock.")
        @PositiveOrZero(message = "El stock debe ser cero o mayor.") Integer stock) {
}
