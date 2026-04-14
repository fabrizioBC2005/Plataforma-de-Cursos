package com.plataforma.cursos.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LessonResponse {
    private Long id;
    private String title;
    private String videoUrl;
    private int durationSeconds;
    private int orderIndex;
    private Long moduleId;
}