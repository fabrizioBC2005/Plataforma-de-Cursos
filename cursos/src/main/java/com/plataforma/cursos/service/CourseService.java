package com.plataforma.cursos.service;

import com.plataforma.cursos.dto.request.CourseRequest;
import com.plataforma.cursos.dto.response.CourseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface CourseService {
    CourseResponse createCourse(CourseRequest request, Long instructorId);
    CourseResponse updateCourse(Long courseId, CourseRequest request, Long instructorId);
    CourseResponse findById(Long id);
    Page<CourseResponse> findAllPublished(Pageable pageable);
    Page<CourseResponse> search(String keyword, Pageable pageable);
    List<CourseResponse> findByInstructor(Long instructorId);
    List<CourseResponse> findPendingApproval();
    CourseResponse publishCourse(Long courseId);
    void deleteCourse(Long courseId, Long instructorId);
}