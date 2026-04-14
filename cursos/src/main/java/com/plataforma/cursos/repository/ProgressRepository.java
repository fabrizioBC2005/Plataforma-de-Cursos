package com.plataforma.cursos.repository;

import com.plataforma.cursos.entity.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressRepository extends JpaRepository<Progress, Long> {

    List<Progress> findByEnrollmentId(Long enrollmentId);

    Optional<Progress> findByEnrollmentIdAndLessonId(Long enrollmentId, Long lessonId);

    long countByEnrollmentIdAndCompletedTrue(Long enrollmentId);

    @Query("SELECT COUNT(p) * 100.0 / (SELECT COUNT(l) FROM Lesson l WHERE l.module.course.id = :courseId) FROM Progress p WHERE p.enrollment.id = :enrollmentId AND p.completed = true")
    Double calculateProgressPercentage(@Param("enrollmentId") Long enrollmentId, @Param("courseId") Long courseId);
}