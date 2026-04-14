package com.plataforma.cursos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email inválido")
    @Pattern(
        regexp = "^[a-zA-Z0-9._%+\\-]+@(gmail\\.com|hotmail\\.com|outlook\\.com|yahoo\\.com)$",
        message = "Solo se permiten correos Gmail, Hotmail, Outlook o Yahoo"
    )
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}