package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.request.LessonRequest;
import com.plataforma.cursos.dto.request.ModuleRequest;
import com.plataforma.cursos.dto.response.LessonResponse;
import com.plataforma.cursos.dto.response.ModuleResponse;
import com.plataforma.cursos.entity.Course;
import com.plataforma.cursos.entity.Lesson;
import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.exception.BusinessException;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses/{courseId}/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleRepository  moduleRepository;
    private final LessonRepository  lessonRepository;
    private final CourseRepository  courseRepository;
    private final UserRepository    userRepository;

    @GetMapping
    public ResponseEntity<List<ModuleResponse>> getModules(
            @PathVariable Long courseId) {

        courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        return ResponseEntity.ok(
            moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream()
                .map(m -> buildModuleResponse(m))
                .collect(Collectors.toList()));
    }

    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ModuleResponse> createModule(
            @PathVariable Long courseId,
            @Valid @RequestBody ModuleRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        User instructor = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new BusinessException("No tienes permiso para editar este curso");
        }

        com.plataforma.cursos.entity.Module module =
            com.plataforma.cursos.entity.Module.builder()
                .title(request.getTitle())
                .orderIndex(request.getOrderIndex())
                .course(course)
                .build();

        return ResponseEntity.ok(
            buildModuleResponse(moduleRepository.save(module)));
    }

    @PutMapping("/{moduleId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ModuleResponse> updateModule(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @Valid @RequestBody ModuleRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        User instructor = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new BusinessException("No tienes permiso para editar este curso");
        }

        com.plataforma.cursos.entity.Module module = moduleRepository.findById(moduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Módulo", moduleId));

        module.setTitle(request.getTitle());
        module.setOrderIndex(request.getOrderIndex());

        return ResponseEntity.ok(buildModuleResponse(moduleRepository.save(module)));
    }

    @DeleteMapping("/{moduleId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<Void> deleteModule(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        User instructor = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new BusinessException("No tienes permiso para eliminar este módulo");
        }

        com.plataforma.cursos.entity.Module module = moduleRepository.findById(moduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Módulo", moduleId));

        moduleRepository.delete(module);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{moduleId}/lessons")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<LessonResponse> createLesson(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @Valid @RequestBody LessonRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        User instructor = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new BusinessException("No tienes permiso para editar este curso");
        }

        com.plataforma.cursos.entity.Module module = moduleRepository.findById(moduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Módulo", moduleId));

        Lesson lesson = Lesson.builder()
            .title(request.getTitle())
            .videoUrl(request.getVideoUrl())
            .durationSeconds(request.getDurationSeconds())
            .orderIndex(request.getOrderIndex())
            .module(module)
            .build();

        return ResponseEntity.ok(buildLessonResponse(lessonRepository.save(lesson)));
    }

    @GetMapping("/{moduleId}/lessons")
    public ResponseEntity<List<LessonResponse>> getLessons(
            @PathVariable Long courseId,
            @PathVariable Long moduleId) {

        moduleRepository.findById(moduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Módulo", moduleId));

        return ResponseEntity.ok(
            lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId)
                .stream()
                .map(l -> buildLessonResponse(l))
                .collect(Collectors.toList()));
    }

    @PutMapping("/{moduleId}/lessons/{lessonId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<LessonResponse> updateLesson(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @PathVariable Long lessonId,
            @Valid @RequestBody LessonRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        User instructor = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new BusinessException("No tienes permiso para editar este curso");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
            .orElseThrow(() -> new ResourceNotFoundException("Lección", lessonId));

        lesson.setTitle(request.getTitle());
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setDurationSeconds(request.getDurationSeconds());
        lesson.setOrderIndex(request.getOrderIndex());

        return ResponseEntity.ok(buildLessonResponse(lessonRepository.save(lesson)));
    }

    @DeleteMapping("/{moduleId}/lessons/{lessonId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<Void> deleteLesson(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @PathVariable Long lessonId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        User instructor = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new BusinessException("No tienes permiso para eliminar esta lección");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
            .orElseThrow(() -> new ResourceNotFoundException("Lección", lessonId));

        lessonRepository.delete(lesson);
        return ResponseEntity.noContent().build();
    }

    private ModuleResponse buildModuleResponse(
            com.plataforma.cursos.entity.Module m) {

        List<LessonResponse> lessons = lessonRepository
            .findByModuleIdOrderByOrderIndexAsc(m.getId())
            .stream()
            .map(l -> buildLessonResponse(l))
            .collect(Collectors.toList());

        return ModuleResponse.builder()
            .id(m.getId())
            .title(m.getTitle())
            .orderIndex(m.getOrderIndex())
            .courseId(m.getCourse().getId())
            .lessons(lessons)
            .build();
    }

    private LessonResponse buildLessonResponse(Lesson l) {
        return LessonResponse.builder()
            .id(l.getId())
            .title(l.getTitle())
            .videoUrl(l.getVideoUrl())
            .durationSeconds(l.getDurationSeconds())
            .orderIndex(l.getOrderIndex())
            .moduleId(l.getModule().getId())
            .build();
    }
}