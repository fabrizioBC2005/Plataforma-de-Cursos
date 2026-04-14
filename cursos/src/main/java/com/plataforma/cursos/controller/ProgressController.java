package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.response.ProgressResponse;
import com.plataforma.cursos.entity.*;
import com.plataforma.cursos.exception.BusinessException;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressRepository   progressRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository     lessonRepository;
    private final UserRepository       userRepository;

    // POST /api/progress/{courseId}/lessons/{lessonId} — marcar lección completada
    @PostMapping("/{courseId}/lessons/{lessonId}")
    public ResponseEntity<ProgressResponse> markCompleted(
            @PathVariable Long courseId,
            @PathVariable Long lessonId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Enrollment enrollment = enrollmentRepository
            .findByUserIdAndCourseId(user.getId(), courseId)
            .orElseThrow(() -> new BusinessException(
                "Debes inscribirte en el curso primero"));

        Lesson lesson = lessonRepository.findById(lessonId)
            .orElseThrow(() -> new ResourceNotFoundException("Lección", lessonId));

        Progress progress = progressRepository
            .findByEnrollmentIdAndLessonId(enrollment.getId(), lessonId)
            .orElse(Progress.builder()
                .enrollment(enrollment)
                .lesson(lesson)
                .build());

        progress.setCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        progressRepository.save(progress);

        // Calcular porcentaje y marcar como completado si llega al 100%
        Double percentage = progressRepository
            .calculateProgressPercentage(enrollment.getId(), courseId);

        if (percentage != null && percentage >= 100.0) {
            enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
            enrollmentRepository.save(enrollment);
        }

        return ResponseEntity.ok(toResponse(progress));
    }

    // GET /api/progress/{courseId} — ver progreso en un curso
    @GetMapping("/{courseId}")
    public ResponseEntity<List<ProgressResponse>> getCourseProgress(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Enrollment enrollment = enrollmentRepository
            .findByUserIdAndCourseId(user.getId(), courseId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Inscripción no encontrada"));

        List<ProgressResponse> progressList = progressRepository
            .findByEnrollmentId(enrollment.getId())
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());

        return ResponseEntity.ok(progressList);
    }

    // GET /api/progress/{courseId}/percentage — porcentaje de avance
    @GetMapping("/{courseId}/percentage")
    public ResponseEntity<Double> getProgressPercentage(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Enrollment enrollment = enrollmentRepository
            .findByUserIdAndCourseId(user.getId(), courseId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Inscripción no encontrada"));

        Double percentage = progressRepository
            .calculateProgressPercentage(enrollment.getId(), courseId);

        return ResponseEntity.ok(percentage != null ? percentage : 0.0);
    }

    private ProgressResponse toResponse(Progress p) {
        return ProgressResponse.builder()
            .lessonId(p.getLesson().getId())
            .lessonTitle(p.getLesson().getTitle())
            .completed(p.isCompleted())
            .completedAt(p.getCompletedAt())
            .build();
    }
}