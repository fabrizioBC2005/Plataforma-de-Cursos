package com.plataforma.cursos.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EnrollmentResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String status;
    private LocalDateTime enrolledAt;
    private Double progressPercentage;
}