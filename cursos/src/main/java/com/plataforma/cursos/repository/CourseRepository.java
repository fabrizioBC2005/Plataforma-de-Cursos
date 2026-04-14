package com.plataforma.cursos.repository;

import com.plataforma.cursos.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    Page<Course> findByPublishedTrue(Pageable pageable);
    Page<Course> findByCategoryIdAndPublishedTrue(Long categoryId, Pageable pageable);
    List<Course> findByInstructorId(Long instructorId);
    List<Course> findByPublishedFalse();
    long countByPublishedTrue();
    long countByPublishedFalse();

    @Query("SELECT c FROM Course c WHERE c.published = true AND (LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY c.createdAt DESC")
    Page<Course> searchPublished(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.course.id = :courseId")
    Double getAverageRatingByCourse(@Param("courseId") Long courseId);

    boolean existsByIdAndInstructorId(Long courseId, Long instructorId);

    @Query("SELECT c FROM Course c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Course> searchAllCourses(@Param("keyword") String keyword);
}