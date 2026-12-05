package cl.rinconsur.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitarRecuperacionRequest(
        @NotBlank(message = "El correo es obligatorio")
        String correo
) {
}
