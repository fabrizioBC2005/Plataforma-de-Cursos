package com.plataforma.cursos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CourseRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 5, max = 200)
    private String title;

    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    @NotNull
    @PositiveOrZero(message = "El precio no puede ser negativo")
    private Double price;

    private Long categoryId;
}