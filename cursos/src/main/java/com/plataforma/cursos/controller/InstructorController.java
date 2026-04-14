package com.plataforma.cursos.controller;

import com.plataforma.cursos.dto.request.CourseRequest;
import com.plataforma.cursos.dto.response.CourseResponse;
import com.plataforma.cursos.entity.*;
import com.plataforma.cursos.exception.BusinessException;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.mapper.CourseMapper;
import com.plataforma.cursos.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/instructor")
@RequiredArgsConstructor
@PreAuthorize("hasRole('INSTRUCTOR')")
public class InstructorController {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ReviewRepository reviewRepository;
    private final CourseMapper courseMapper;

    // ==================== CATEGORÍAS PÚBLICAS ====================

    @GetMapping("/categories")
    @PreAuthorize("permitAll()")
    public ResponseEntity<List<Category>> getCategories() {
        return ResponseEntity.ok(categoryRepository.findAll());
    }

    // ==================== CURSOS ====================

    @GetMapping("/courses")
    public ResponseEntity<List<CourseResponse>> myCourses(
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        return ResponseEntity.ok(
                courseRepository.findByInstructorId(instructor.getId())
                        .stream().map(courseMapper::toResponse)
                        .collect(Collectors.toList()));
    }

    @PostMapping("/courses")
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Categoría", request.getCategoryId()));
        }

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .published(false)
                .instructor(instructor)
                .category(category)
                .build();

        return ResponseEntity.ok(courseMapper.toResponse(courseRepository.save(course)));
    }

    @PutMapping("/courses/{courseId}")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        Course course = getCourseIfOwner(courseId, instructor);

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Categoría", request.getCategoryId()));
            course.setCategory(category);
        }

        return ResponseEntity.ok(courseMapper.toResponse(courseRepository.save(course)));
    }

    @DeleteMapping("/courses/{courseId}")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        Course course = getCourseIfOwner(courseId, instructor);
        courseRepository.delete(course);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/courses/{courseId}/submit")
    public ResponseEntity<CourseResponse> submitForReview(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        Course course = getCourseIfOwner(courseId, instructor);
        course.setPublished(false);
        return ResponseEntity.ok(courseMapper.toResponse(courseRepository.save(course)));
    }

    // ==================== IMAGEN ====================

    @PostMapping("/courses/{courseId}/image")
    public ResponseEntity<CourseResponse> uploadCourseImage(
            @PathVariable Long courseId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        User instructor = getInstructor(userDetails);
        Course course = getCourseIfOwner(courseId, instructor);

        Path uploadPath = Paths.get("uploads");
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalName = Objects.requireNonNull(file.getOriginalFilename());
        String extension = originalName.substring(originalName.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + extension;

        Files.copy(file.getInputStream(),
                uploadPath.resolve(fileName),
                StandardCopyOption.REPLACE_EXISTING);

        course.setImageUrl("/uploads/" + fileName);
        return ResponseEntity.ok(courseMapper.toResponse(courseRepository.save(course)));
    }

    // ==================== ESTUDIANTES ====================

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<List<Map<String, Object>>> getCourseStudents(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        getCourseIfOwner(courseId, instructor);

        List<Enrollment> enrollments = enrollmentRepository.findAll()
                .stream()
                .filter(e -> e.getCourse().getId().equals(courseId))
                .collect(Collectors.toList());

        return ResponseEntity.ok(
                enrollments.stream().map(e -> Map.<String, Object>of(
                        "id", e.getId(),
                        "studentName", e.getUser().getFirstName() + " " + e.getUser().getLastName(),
                        "studentEmail", e.getUser().getEmail(),
                        "status", e.getStatus().name(),
                        "enrolledAt", e.getEnrolledAt().toString())).collect(Collectors.toList()));
    }

    // ==================== RESEÑAS ====================

    @GetMapping("/courses/{courseId}/reviews")
    public ResponseEntity<List<Map<String, Object>>> getCourseReviews(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        getCourseIfOwner(courseId, instructor);

        return ResponseEntity.ok(
                reviewRepository.findByCourseIdOrderByCreatedAtDesc(courseId)
                        .stream().map(r -> Map.<String, Object>of(
                                "id", r.getId(),
                                "userName", r.getUser().getFirstName() + " " + r.getUser().getLastName(),
                                "rating", r.getRating(),
                                "comment", r.getComment() != null ? r.getComment() : "",
                                "createdAt", r.getCreatedAt().toString()))
                        .collect(Collectors.toList()));
    }

    // ==================== ESTADÍSTICAS ====================

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        List<Course> courses = courseRepository.findByInstructorId(instructor.getId());

        long totalStudents = courses.stream()
                .mapToLong(c -> enrollmentRepository.countByCourseId(c.getId()))
                .sum();

        long publishedCourses = courses.stream().filter(Course::isPublished).count();
        long pendingCourses = courses.stream().filter(c -> !c.isPublished()).count();

        double totalRevenue = courses.stream()
                .mapToDouble(c -> c.getPrice() * enrollmentRepository.countByCourseId(c.getId()))
                .sum();

        List<Map<String, Object>> courseStats = courses.stream()
                .map(c -> Map.<String, Object>of(
                        "id", c.getId(),
                        "title", c.getTitle(),
                        "students", enrollmentRepository.countByCourseId(c.getId()),
                        "revenue", c.getPrice() * enrollmentRepository.countByCourseId(c.getId()),
                        "published", c.isPublished(),
                        "price", c.getPrice()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "totalCourses", courses.size(),
                "publishedCourses", publishedCourses,
                "pendingCourses", pendingCourses,
                "totalStudents", totalStudents,
                "totalRevenue", totalRevenue,
                "courseStats", courseStats));
    }

    // ==================== HELPERS ====================

    private User getInstructor(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private Course getCourseIfOwner(Long courseId, User instructor) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));
        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new BusinessException("No tienes permiso para este curso");
        }
        return course;
    }
    // ==================== PERFIL ====================

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);

        return ResponseEntity.ok(Map.ofEntries(
                Map.entry("id", instructor.getId()),
                Map.entry("firstName", instructor.getFirstName()),
                Map.entry("lastName", instructor.getLastName()),
                Map.entry("email", instructor.getEmail()),
                Map.entry("phone", instructor.getPhone() != null ? instructor.getPhone() : ""),
                Map.entry("avatarUrl", instructor.getAvatarUrl() != null ? instructor.getAvatarUrl() : ""),
                Map.entry("profession", instructor.getProfession() != null ? instructor.getProfession() : ""),
                Map.entry("nationality", instructor.getNationality() != null ? instructor.getNationality() : ""),
                Map.entry("specialization",
                        instructor.getSpecialization() != null ? instructor.getSpecialization() : ""),
                Map.entry("bio", instructor.getBio() != null ? instructor.getBio() : ""),
                Map.entry("website", instructor.getWebsite() != null ? instructor.getWebsite() : ""),
                Map.entry("linkedin", instructor.getLinkedin() != null ? instructor.getLinkedin() : ""),
                Map.entry("twitter", instructor.getTwitter() != null ? instructor.getTwitter() : ""),
                Map.entry("age", instructor.getAge() != null ? instructor.getAge() : 0),
                Map.entry("yearsOfExperience",
                        instructor.getYearsOfExperience() != null ? instructor.getYearsOfExperience() : 0)));
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);

        if (body.containsKey("firstName"))
            instructor.setFirstName((String) body.get("firstName"));
        if (body.containsKey("lastName"))
            instructor.setLastName((String) body.get("lastName"));
        if (body.containsKey("phone"))
            instructor.setPhone((String) body.get("phone"));
        if (body.containsKey("profession"))
            instructor.setProfession((String) body.get("profession"));
        if (body.containsKey("nationality"))
            instructor.setNationality((String) body.get("nationality"));
        if (body.containsKey("specialization"))
            instructor.setSpecialization((String) body.get("specialization"));
        if (body.containsKey("bio"))
            instructor.setBio((String) body.get("bio"));
        if (body.containsKey("website"))
            instructor.setWebsite((String) body.get("website"));
        if (body.containsKey("linkedin"))
            instructor.setLinkedin((String) body.get("linkedin"));
        if (body.containsKey("twitter"))
            instructor.setTwitter((String) body.get("twitter"));
        if (body.containsKey("age") && body.get("age") != null)
            instructor.setAge(Integer.valueOf(body.get("age").toString()));
        if (body.containsKey("yearsOfExperience") && body.get("yearsOfExperience") != null)
            instructor.setYearsOfExperience(Integer.valueOf(body.get("yearsOfExperience").toString()));

        userRepository.save(instructor);
        return getProfile(userDetails);
    }

    @PostMapping("/profile/avatar")
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        User instructor = getInstructor(userDetails);

        Path uploadPath = Paths.get("uploads");
        if (!Files.exists(uploadPath))
            Files.createDirectories(uploadPath);

        String originalName = Objects.requireNonNull(file.getOriginalFilename());
        String extension = originalName.substring(originalName.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + extension;

        Files.copy(file.getInputStream(),
                uploadPath.resolve(fileName),
                StandardCopyOption.REPLACE_EXISTING);

        instructor.setAvatarUrl("/uploads/" + fileName);
        userRepository.save(instructor);

        return getProfile(userDetails);
    }

    @DeleteMapping("/profile/avatar")
    public ResponseEntity<Map<String, Object>> deleteAvatar(
            @AuthenticationPrincipal UserDetails userDetails) {
        User instructor = getInstructor(userDetails);
        instructor.setAvatarUrl(null);
        userRepository.save(instructor);
        return getProfile(userDetails);
    }
    // ==================== PERFIL PÚBLICO ====================

@GetMapping("/public/{instructorId}")
@PreAuthorize("permitAll()")
public ResponseEntity<Map<String, Object>> getPublicProfile(
        @PathVariable Long instructorId) {

    User instructor = userRepository.findById(instructorId)
        .orElseThrow(() -> new ResourceNotFoundException("Instructor", instructorId));

    List<Course> courses = courseRepository.findByInstructorId(instructorId)
        .stream()
        .filter(Course::isPublished)
        .collect(Collectors.toList());

    long totalStudents = courses.stream()
        .mapToLong(c -> enrollmentRepository.countByCourseId(c.getId()))
        .sum();

    List<Map<String, Object>> courseList = courses.stream()
        .map(c -> Map.<String, Object>of(
            "id", c.getId(),
            "title", c.getTitle(),
            "description", c.getDescription() != null ? c.getDescription() : "",
            "price", c.getPrice(),
            "imageUrl", c.getImageUrl() != null ? c.getImageUrl() : "",
            "categoryName", c.getCategory() != null ? c.getCategory().getName() : "",
            "students", enrollmentRepository.countByCourseId(c.getId())
        ))
        .collect(Collectors.toList());

    return ResponseEntity.ok(Map.ofEntries(
        Map.entry("id", instructor.getId()),
        Map.entry("firstName", instructor.getFirstName()),
        Map.entry("lastName", instructor.getLastName()),
        Map.entry("email", instructor.getEmail()),
        Map.entry("avatarUrl", instructor.getAvatarUrl() != null ? instructor.getAvatarUrl() : ""),
        Map.entry("profession", instructor.getProfession() != null ? instructor.getProfession() : ""),
        Map.entry("nationality", instructor.getNationality() != null ? instructor.getNationality() : ""),
        Map.entry("specialization", instructor.getSpecialization() != null ? instructor.getSpecialization() : ""),
        Map.entry("bio", instructor.getBio() != null ? instructor.getBio() : ""),
        Map.entry("website", instructor.getWebsite() != null ? instructor.getWebsite() : ""),
        Map.entry("linkedin", instructor.getLinkedin() != null ? instructor.getLinkedin() : ""),
        Map.entry("twitter", instructor.getTwitter() != null ? instructor.getTwitter() : ""),
        Map.entry("age", instructor.getAge() != null ? instructor.getAge() : 0),
        Map.entry("yearsOfExperience", instructor.getYearsOfExperience() != null ? instructor.getYearsOfExperience() : 0),
        Map.entry("totalCourses", courses.size()),
        Map.entry("totalStudents", totalStudents),
        Map.entry("courses", courseList)
    ));
}
}