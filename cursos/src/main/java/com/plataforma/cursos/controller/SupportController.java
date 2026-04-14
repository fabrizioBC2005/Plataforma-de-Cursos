package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.response.ReviewResponse;
import com.plataforma.cursos.dto.response.UserResponse;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.mapper.UserMapper;
import com.plataforma.cursos.repository.CourseRepository;
import com.plataforma.cursos.repository.EnrollmentRepository;
import com.plataforma.cursos.repository.ReviewRepository;
import com.plataforma.cursos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPPORT')")
public class SupportController {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserMapper userMapper;

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(
            userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/users/search")
    public ResponseEntity<List<UserResponse>> searchUsers(@RequestParam String keyword) {
        return ResponseEntity.ok(
            userRepository.searchByKeyword(keyword)
                .stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(
            userMapper.toResponse(
                userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario", id))));
    }

    @PutMapping("/users/{id}/disable")
    public ResponseEntity<Void> disableUser(@PathVariable Long id) {
        var user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        user.setEnabled(false);
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/enable")
    public ResponseEntity<Void> enableUser(@PathVariable Long id) {
        var user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        user.setEnabled(true);
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Map<String, Object>>> getAllCourses() {
        return ResponseEntity.ok(
            courseRepository.findAll()
                .stream()
                .map(c -> Map.<String, Object>of(
                    "id", c.getId(),
                    "title", c.getTitle(),
                    "price", c.getPrice(),
                    "published", c.isPublished(),
                    "instructorName", c.getInstructor() != null ?
                        c.getInstructor().getFirstName() + " " + c.getInstructor().getLastName() : "",
                    "categoryName", c.getCategory() != null ? c.getCategory().getName() : ""
                ))
                .collect(Collectors.toList())
        );
    }

    @GetMapping("/enrollments")
    public ResponseEntity<List<Map<String, Object>>> getAllEnrollments() {
        return ResponseEntity.ok(
            enrollmentRepository.findAll()
                .stream()
                .map(e -> Map.<String, Object>of(
                    "id", e.getId(),
                    "userName", e.getUser().getFirstName() + " " + e.getUser().getLastName(),
                    "userEmail", e.getUser().getEmail(),
                    "courseTitle", e.getCourse().getTitle(),
                    "status", e.getStatus().name(),
                    "enrolledAt", e.getEnrolledAt() != null ? e.getEnrolledAt().toString() : ""
                ))
                .collect(Collectors.toList())
        );
    }

    @GetMapping("/reviews/recent")
    public ResponseEntity<List<ReviewResponse>> getRecentReviews(
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(
            reviewRepository.findRecentReviews(PageRequest.of(0, limit))
                .stream()
                .map(r -> ReviewResponse.builder()
                    .id(r.getId())
                    .userId(r.getUser().getId())
                    .userName(r.getUser().getFirstName() + " " + r.getUser().getLastName())
                    .courseId(r.getCourse().getId())
                    .courseTitle(r.getCourse().getTitle())
                    .rating(r.getRating())
                    .comment(r.getComment())
                    .createdAt(r.getCreatedAt())
                    .build())
                .collect(Collectors.toList()));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        var review = reviewRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reseña", id));
        reviewRepository.delete(review);
        return ResponseEntity.noContent().build();
    }
}