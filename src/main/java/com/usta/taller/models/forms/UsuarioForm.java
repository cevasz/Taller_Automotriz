package com.usta.taller.models.forms;

import com.usta.taller.entities.UsuarioEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioForm(
        @NotBlank(message = "Escribe los nombres.") @Size(max = 60) String nombres,
        @NotBlank(message = "Escribe el apellido.") @Size(max = 60) String apellido,
        @NotBlank(message = "Escribe el teléfono.")
        @Pattern(regexp = "(?:[+]?[0-9]{7,15})?", message = "Escribe un número de teléfono válido.") String telefono,
        @NotBlank(message = "Escribe el correo.") @Email(message = "Escribe un correo válido.")
        @Size(max = 100) String gmail,
        @NotNull(message = "Selecciona el rol.") Long rolId,
        @Size(max = 72, message = "La contraseña admite hasta 72 caracteres.")
        @Pattern(regexp = "(?s)(?:.{8,})?", message = "La contraseña debe tener al menos 8 caracteres.") String clave) {

    public static UsuarioForm desde(UsuarioEntity usuario) {
        return new UsuarioForm(usuario.getNombres(), usuario.getApellido(), usuario.getTelefono(),
                usuario.getGmail(), usuario.getRol().getId(), null);
    }
}
