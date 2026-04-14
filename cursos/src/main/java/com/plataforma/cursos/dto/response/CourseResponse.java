package com.plataforma.cursos.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private Double price;
    private boolean published;
    private String instructorName;
    private String categoryName;
    private String imageUrl;
    private LocalDateTime createdAt;
    private Long instructorId;
}