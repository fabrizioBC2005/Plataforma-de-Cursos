package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.response.EnrollmentResponse;
import com.plataforma.cursos.entity.Enrollment;
import com.plataforma.cursos.entity.Enrollment.EnrollmentStatus;
import com.plataforma.cursos.entity.Course;
import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.exception.BusinessException;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ProgressRepository progressRepository;

    @PostMapping("/{courseId}")
    public ResponseEntity<EnrollmentResponse> enroll(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        if (!course.isPublished()) {
            throw new BusinessException("El curso no está disponible");
        }

        if (enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId)) {
            throw new BusinessException("Ya estás inscrito en este curso");
        }

        Enrollment enrollment = Enrollment.builder()
            .user(user)
            .course(course)
            .status(EnrollmentStatus.ACTIVE)
            .build();

        enrollment = enrollmentRepository.save(enrollment);

        return ResponseEntity.ok(toResponse(enrollment));
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> cancelEnrollment(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Enrollment enrollment = enrollmentRepository
            .findByUserIdAndCourseId(user.getId(), courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Inscripción no encontrada"));

        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        enrollmentRepository.save(enrollment);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<EnrollmentResponse>> myEnrollments(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        List<EnrollmentResponse> enrollments = enrollmentRepository
            .findByUserIdAndStatus(user.getId(), EnrollmentStatus.ACTIVE)
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());

        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/{courseId}/check")
    public ResponseEntity<Boolean> checkEnrollment(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        return ResponseEntity.ok(
            enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId));
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        Double progress = progressRepository
            .calculateProgressPercentage(e.getId(), e.getCourse().getId());

        return EnrollmentResponse.builder()
            .id(e.getId())
            .courseId(e.getCourse().getId())
            .courseTitle(e.getCourse().getTitle())
            .status(e.getStatus().name())
            .enrolledAt(e.getEnrolledAt())
            .progressPercentage(progress != null ? progress : 0.0)
            .build();
    }
}