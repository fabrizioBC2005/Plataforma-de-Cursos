package com.plataforma.cursos.mapper;

import com.plataforma.cursos.dto.response.CourseResponse;
import com.plataforma.cursos.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {
    public CourseResponse toResponse(Course course) {
        return CourseResponse.builder()
            .id(course.getId())
            .title(course.getTitle())
            .description(course.getDescription())
            .price(course.getPrice())
            .published(course.isPublished())
            .instructorName(course.getInstructor().getFirstName()
                + " " + course.getInstructor().getLastName())
            .categoryName(course.getCategory() != null
                ? course.getCategory().getName() : null)
            .imageUrl(course.getImageUrl())
            .createdAt(course.getCreatedAt())
            .instructorId(course.getInstructor().getId())
            .build();
    }
}