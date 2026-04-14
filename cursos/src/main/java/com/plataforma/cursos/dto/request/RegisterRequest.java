package com.plataforma.cursos.dto.request;

import com.plataforma.cursos.validation.ValidPhone;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100)
    private String lastName;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email inválido")
    @Pattern(
        regexp = "^[a-zA-Z0-9._%+\\-]+@(gmail\\.com|hotmail\\.com|outlook\\.com|yahoo\\.com)$",
        message = "Solo se permiten correos Gmail, Hotmail, Outlook o Yahoo"
    )
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "Mínimo 6 caracteres")
    private String password;

    @ValidPhone
    private String phone;

    private String role;
}