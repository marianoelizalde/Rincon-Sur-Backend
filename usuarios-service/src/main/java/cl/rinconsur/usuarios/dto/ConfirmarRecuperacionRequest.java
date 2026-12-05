package cl.rinconsur.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmarRecuperacionRequest(
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotBlank(message = "El código es obligatorio")
        String codigo,

        @NotBlank(message = "La contraseña nueva es obligatoria")
        String nuevaContrasena
) {
}
