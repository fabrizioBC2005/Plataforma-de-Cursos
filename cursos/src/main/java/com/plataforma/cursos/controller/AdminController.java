package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.response.CourseResponse;
import com.plataforma.cursos.dto.response.UserResponse;
import com.plataforma.cursos.entity.Category;
import com.plataforma.cursos.entity.Course;
import com.plataforma.cursos.entity.Role;
import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.mapper.CourseMapper;
import com.plataforma.cursos.mapper.UserMapper;
import com.plataforma.cursos.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CategoryRepository categoryRepository;
    private final RoleRepository roleRepository;
    private final ReviewRepository reviewRepository;
    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final PasswordEncoder passwordEncoder;

    // ==================== USUARIOS ====================

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(
            userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/users/search")
    public ResponseEntity<List<UserResponse>> searchUsers(@RequestParam String keyword) {
        return ResponseEntity.ok(
            userRepository.searchByKeyword(keyword).stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody Map<String, String> body) {
        if (userRepository.existsByEmail(body.get("email"))) {
            return ResponseEntity.badRequest().build();
        }
        Role.RoleName roleName = Role.RoleName.valueOf(
            body.getOrDefault("role", "ROLE_STUDENT"));
        Role role = roleRepository.findByName(roleName)
            .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        User user = new User();
        user.setFirstName(body.get("firstName"));
        user.setLastName(body.get("lastName"));
        user.setEmail(body.get("email"));
        user.setPassword(passwordEncoder.encode(body.get("password")));
        user.setEnabled(true);
        user.setRoles(Set.of(role));
        return ResponseEntity.ok(userMapper.toResponse(userRepository.save(user)));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        if (body.containsKey("firstName")) user.setFirstName(body.get("firstName"));
        if (body.containsKey("lastName")) user.setLastName(body.get("lastName"));
        if (body.containsKey("email")) user.setEmail(body.get("email"));
        if (body.containsKey("phone")) user.setPhone(body.get("phone"));
        if (body.containsKey("role")) {
            Role.RoleName roleName = Role.RoleName.valueOf(body.get("role"));
            Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
            user.setRoles(Set.of(role));
        }
        return ResponseEntity.ok(userMapper.toResponse(userRepository.save(user)));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/disable")
    public ResponseEntity<Void> disableUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        user.setEnabled(false);
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/enable")
    public ResponseEntity<Void> enableUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        user.setEnabled(true);
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    // ==================== CURSOS ====================

    @GetMapping("/courses")
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        return ResponseEntity.ok(
            courseRepository.findAll().stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @PutMapping("/courses/{id}")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", id));
        if (body.containsKey("title")) course.setTitle((String) body.get("title"));
        if (body.containsKey("description")) course.setDescription((String) body.get("description"));
        if (body.containsKey("price")) course.setPrice(Double.valueOf(body.get("price").toString()));
        return ResponseEntity.ok(courseMapper.toResponse(courseRepository.save(course)));
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", id));
        courseRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses/pending")
    public ResponseEntity<List<CourseResponse>> getPendingCourses() {
        return ResponseEntity.ok(
            courseRepository.findByPublishedFalse().stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @PutMapping("/courses/{id}/publish")
    public ResponseEntity<CourseResponse> publishCourse(@PathVariable Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", id));
        course.setPublished(true);
        return ResponseEntity.ok(courseMapper.toResponse(courseRepository.save(course)));
    }

    @PutMapping("/courses/{id}/unpublish")
    public ResponseEntity<CourseResponse> unpublishCourse(@PathVariable Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", id));
        course.setPublished(false);
        return ResponseEntity.ok(courseMapper.toResponse(courseRepository.save(course)));
    }

    // ==================== CATEGORÍAS ====================

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryRepository.findAll());
    }

    @PostMapping("/categories")
    public ResponseEntity<Category> createCategory(@RequestBody Map<String, String> body) {
        if (categoryRepository.existsByName(body.get("name"))) {
            return ResponseEntity.badRequest().build();
        }
        Category category = new Category();
        category.setName(body.get("name"));
        category.setSlug(body.get("name").toLowerCase().replace(" ", "-"));
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Categoría", id));
        category.setName(body.get("name"));
        category.setSlug(body.get("name").toLowerCase().replace(" ", "-"));
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Categoría", id));
        categoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== INSCRIPCIONES ====================

    @GetMapping("/enrollments")
    public ResponseEntity<List<Map<String, Object>>> getAllEnrollments() {
        return ResponseEntity.ok(
            enrollmentRepository.findAll().stream()
                .map(e -> Map.<String, Object>of(
                    "id", e.getId(),
                    "userName", e.getUser().getFirstName() + " " + e.getUser().getLastName(),
                    "userEmail", e.getUser().getEmail(),
                    "courseTitle", e.getCourse().getTitle(),
                    "status", e.getStatus().name(),
                    "enrolledAt", e.getEnrolledAt().toString()
                ))
                .collect(Collectors.toList()));
    }

    @DeleteMapping("/enrollments/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        enrollmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Inscripción", id));
        enrollmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== RESEÑAS ====================

    @GetMapping("/reviews")
    public ResponseEntity<List<Map<String, Object>>> getAllReviews() {
        return ResponseEntity.ok(
            reviewRepository.findAll().stream()
                .map(r -> Map.<String, Object>of(
                    "id", r.getId(),
                    "userName", r.getUser().getFirstName() + " " + r.getUser().getLastName(),
                    "courseTitle", r.getCourse().getTitle(),
                    "rating", r.getRating(),
                    "comment", r.getComment() != null ? r.getComment() : "",
                    "createdAt", r.getCreatedAt().toString()
                ))
                .collect(Collectors.toList()));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reseña", id));
        reviewRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== ESTADÍSTICAS ====================

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalUsers = userRepository.count();
        long totalCourses = courseRepository.count();
        long totalEnrollments = enrollmentRepository.count();
        long publishedCourses = courseRepository.countByPublishedTrue();
        long pendingCourses = courseRepository.countByPublishedFalse();

        double totalRevenue = courseRepository.findAll().stream()
            .mapToDouble(course ->
                course.getPrice() * enrollmentRepository.countByCourseId(course.getId()))
            .sum();

        return ResponseEntity.ok(Map.of(
            "totalUsers", totalUsers,
            "totalCourses", totalCourses,
            "totalEnrollments", totalEnrollments,
            "publishedCourses", publishedCourses,
            "pendingCourses", pendingCourses,
            "totalRevenue", totalRevenue
        ));
    }

    @GetMapping("/stats/courses")
    public ResponseEntity<List<Map<String, Object>>> getCourseStats() {
        return ResponseEntity.ok(
            courseRepository.findAll().stream()
                .map(course -> Map.<String, Object>of(
                    "title", course.getTitle(),
                    "enrollments", enrollmentRepository.countByCourseId(course.getId()),
                    "revenue", course.getPrice() *
                        enrollmentRepository.countByCourseId(course.getId()),
                    "price", course.getPrice(),
                    "published", course.isPublished()
                ))
                .collect(Collectors.toList()));
    }

    // ==================== ACTIVIDAD ====================

    @GetMapping("/activity")
    public ResponseEntity<Map<String, Object>> getRecentActivity() {
        List<Map<String, Object>> recentUsers = userRepository.findAll()
            .stream()
            .sorted((a, b) -> b.getId().compareTo(a.getId()))
            .limit(5)
            .map(u -> Map.<String, Object>of(
                "type", "user",
                "message", "Nuevo usuario: " + u.getFirstName() + " " + u.getLastName(),
                "email", u.getEmail(),
                "role", u.getRoles().stream().findFirst()
                    .map(r -> r.getName().toString()).orElse("ROLE_STUDENT")
            ))
            .collect(Collectors.toList());

        List<Map<String, Object>> recentEnrollments = enrollmentRepository.findAll()
            .stream()
            .sorted((a, b) -> b.getId().compareTo(a.getId()))
            .limit(5)
            .map(e -> Map.<String, Object>of(
                "type", "enrollment",
                "message", e.getUser().getFirstName() + " se inscribió en: " +
                    e.getCourse().getTitle(),
                "status", e.getStatus().name()
            ))
            .collect(Collectors.toList());

        List<Map<String, Object>> recentCourses = courseRepository.findAll()
            .stream()
            .sorted((a, b) -> b.getId().compareTo(a.getId()))
            .limit(5)
            .map(c -> Map.<String, Object>of(
                "type", "course",
                "message", "Nuevo curso: " + c.getTitle(),
                "instructor", c.getInstructor().getFirstName() + " " +
                    c.getInstructor().getLastName(),
                "published", c.isPublished()
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
            "recentUsers", recentUsers,
            "recentEnrollments", recentEnrollments,
            "recentCourses", recentCourses
        ));
    }
}