package com.plataforma.cursos.repository;

import com.plataforma.cursos.entity.Review;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    Optional<Review> findByUserIdAndCourseId(Long userId, Long courseId);

    @Query("""
        SELECT r FROM Review r
        ORDER BY r.createdAt DESC
    """)
    List<Review> findRecentReviews(Pageable pageable);
}