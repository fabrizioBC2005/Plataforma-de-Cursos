package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.request.ReviewRequest;
import com.plataforma.cursos.dto.response.ReviewResponse;
import com.plataforma.cursos.entity.*;
import com.plataforma.cursos.exception.BusinessException;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRepository     reviewRepository;
    private final CourseRepository     courseRepository;
    private final UserRepository       userRepository;
    private final EnrollmentRepository enrollmentRepository;

    // GET /api/reviews/course/{courseId} — reseñas de un curso
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<ReviewResponse>> getCourseReviews(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
            reviewRepository.findByCourseIdOrderByCreatedAtDesc(courseId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList()));
    }

    // POST /api/reviews/course/{courseId} — calificar curso
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable Long courseId,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        // Verificar que está inscrito
        if (!enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId)) {
            throw new BusinessException("Debes estar inscrito para calificar");
        }

        // Verificar que no haya calificado antes
        if (reviewRepository.existsByUserIdAndCourseId(user.getId(), courseId)) {
            throw new BusinessException("Ya calificaste este curso");
        }

        Review review = Review.builder()
            .user(user)
            .course(course)
            .rating(request.getRating())
            .comment(request.getComment())
            .build();

        return ResponseEntity.ok(toResponse(reviewRepository.save(review)));
    }

    // DELETE /api/reviews/course/{courseId} — eliminar reseña
    @DeleteMapping("/course/{courseId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Review review = reviewRepository
            .findByUserIdAndCourseId(user.getId(), courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Reseña no encontrada"));

        reviewRepository.delete(review);
        return ResponseEntity.noContent().build();
    }

    private ReviewResponse toResponse(Review r) {
        return ReviewResponse.builder()
            .id(r.getId())
            .userId(r.getUser().getId())
            .userName(r.getUser().getFirstName() + " " + r.getUser().getLastName())
            .courseId(r.getCourse().getId())
            .rating(r.getRating())
            .comment(r.getComment())
            .createdAt(r.getCreatedAt())
            .build();
    }
}