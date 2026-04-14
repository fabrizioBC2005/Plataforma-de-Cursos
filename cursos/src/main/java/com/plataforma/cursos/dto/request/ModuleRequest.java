package com.plataforma.cursos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ModuleRequest {

    @NotBlank(message = "El título del módulo es obligatorio")
    @Size(min = 3, max = 200)
    private String title;

    @NotNull(message = "El orden es obligatorio")
    @Min(value = 1, message = "El orden mínimo es 1")
    private Integer orderIndex;
}