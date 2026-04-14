package com.plataforma.cursos.service.impl;

import com.plataforma.cursos.dto.request.CourseRequest;
import com.plataforma.cursos.dto.response.CourseResponse;
import com.plataforma.cursos.entity.Category;
import com.plataforma.cursos.entity.Course;
import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.exception.BusinessException;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.mapper.CourseMapper;
import com.plataforma.cursos.repository.CategoryRepository;
import com.plataforma.cursos.repository.CourseRepository;
import com.plataforma.cursos.repository.UserRepository;
import com.plataforma.cursos.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest request, Long instructorId) {
        User instructor = userRepository.findById(instructorId)
            .orElseThrow(() -> new ResourceNotFoundException("Instructor", instructorId));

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

        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Long courseId, CourseRequest request,
                                        Long instructorId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        if (!course.getInstructor().getId().equals(instructorId)) {
            throw new BusinessException("No tienes permiso para editar este curso");
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Categoría", request.getCategoryId()));
            course.setCategory(category);
        }

        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", id));
        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseResponse> findAllPublished(Pageable pageable) {
        return courseRepository.findByPublishedTrue(pageable)
            .map(courseMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseResponse> search(String keyword, Pageable pageable) {
        return courseRepository.searchPublished(keyword, pageable)
            .map(courseMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> findByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId)
            .stream()
            .map(courseMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> findPendingApproval() {
        return courseRepository.findByPublishedFalse()
            .stream()
            .map(courseMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CourseResponse publishCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));
        course.setPublished(true);
        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Override
    @Transactional
    public void deleteCourse(Long courseId, Long instructorId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Curso", courseId));

        if (!course.getInstructor().getId().equals(instructorId)) {
            throw new BusinessException("No tienes permiso para eliminar este curso");
        }

        courseRepository.delete(course);
    }
}