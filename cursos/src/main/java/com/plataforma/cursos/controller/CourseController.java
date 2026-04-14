package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.response.CourseResponse;
import com.plataforma.cursos.mapper.CourseMapper;
import com.plataforma.cursos.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseRepository courseRepository;
    private final CourseMapper     courseMapper;

    // GET /api/courses/public
    @GetMapping("/public")
    public ResponseEntity<Page<CourseResponse>> getPublishedCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size,
            Sort.by("createdAt").descending());

        return ResponseEntity.ok(
            courseRepository.findByPublishedTrue(pageable)
                .map(courseMapper::toResponse));
    }

    // GET /api/courses/public/search?keyword=java
    @GetMapping("/public/search")
    public ResponseEntity<Page<CourseResponse>> searchCourses(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
            courseRepository.searchPublished(keyword, pageable)
                .map(courseMapper::toResponse));
    }

    // GET /api/courses/public/{id}
    @GetMapping("/public/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        return courseRepository.findById(id)
            .map(courseMapper::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/courses/instructor?instructorId=2
    @GetMapping("/instructor")
    public ResponseEntity<List<CourseResponse>> getInstructorCourses(
            @RequestParam Long instructorId) {
        return ResponseEntity.ok(
            courseRepository.findByInstructorId(instructorId)
                .stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList()));
    }
}