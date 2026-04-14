package com.plataforma.cursos.repository;

import com.plataforma.cursos.entity.Enrollment;
import com.plataforma.cursos.entity.Enrollment.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByUserIdAndStatus(Long userId, EnrollmentStatus status);
    boolean existsByUserIdAndCourseId(Long userId, Long courseId);
    Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);
    long countByCourseId(Long courseId);
    List<Enrollment> findAll();

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.instructor.id = :instructorId AND e.status = 'ACTIVE'")
    long countActiveEnrollmentsByInstructor(@Param("instructorId") Long instructorId);

    @Query("SELECT e FROM Enrollment e WHERE e.user.id = :userId AND e.status = 'COMPLETED' ORDER BY e.enrolledAt DESC")
    List<Enrollment> findCompletedByUser(@Param("userId") Long userId);
}