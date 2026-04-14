package com.plataforma.cursos.repository;

import com.plataforma.cursos.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findBySlug(String slug);

    boolean existsByName(String name);

    @Query("SELECT DISTINCT c FROM Category c JOIN c.courses co WHERE co.published = true ORDER BY c.name ASC")
    List<Category> findCategoriesWithPublishedCourses();
}