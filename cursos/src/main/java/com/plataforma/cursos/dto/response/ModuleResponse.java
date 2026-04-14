package com.plataforma.cursos.dto.response;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ModuleResponse {
    private Long id;
    private String title;
    private int orderIndex;
    private Long courseId;
    private List<LessonResponse> lessons;
}