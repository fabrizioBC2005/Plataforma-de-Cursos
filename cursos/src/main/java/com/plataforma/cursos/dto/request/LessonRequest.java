package com.plataforma.cursos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LessonRequest {

    @NotBlank(message = "El título de la lección es obligatorio")
    @Size(min = 3, max = 200)
    private String title;

    @Size(max = 500)
    private String videoUrl;

    @Min(value = 0)
    private int durationSeconds;

    @NotNull(message = "El orden es obligatorio")
    @Min(value = 1, message = "El orden mínimo es 1")
    private Integer orderIndex;
}