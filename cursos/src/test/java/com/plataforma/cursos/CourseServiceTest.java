package com.plataforma.cursos;

import com.plataforma.cursos.entity.Category;
import com.plataforma.cursos.entity.Course;
import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock private CourseRepository courseRepository;

    private Course mockCourse;

    @BeforeEach
    void setUp() {
        User instructor = new User();
        instructor.setId(1L);
        instructor.setFirstName("Carlos");
        instructor.setLastName("Instructor");

        Category category = new Category();
        category.setId(1L);
        category.setName("Programación");

        mockCourse = new Course();
        mockCourse.setId(1L);
        mockCourse.setTitle("Spring Boot desde cero");
        mockCourse.setDescription("Aprende Spring Boot");
        mockCourse.setPrice(49.99);
        mockCourse.setPublished(true);
        mockCourse.setInstructor(instructor);
        mockCourse.setCategory(category);
    }

    @Test
    void buscarCursoPorId_existente_retornaCurso() {
        when(courseRepository.findById(1L))
            .thenReturn(Optional.of(mockCourse));

        Optional<Course> result = courseRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Spring Boot desde cero", result.get().getTitle());
        assertEquals(49.99, result.get().getPrice());
    }

    @Test
    void buscarCursoPorId_noExistente_retornaVacio() {
        when(courseRepository.findById(999L))
            .thenReturn(Optional.empty());

        Optional<Course> result = courseRepository.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void listarCursosPublicados_retornaListaCorrecta() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Course> page = new PageImpl<>(List.of(mockCourse));

        when(courseRepository.findByPublishedTrue(pageable)).thenReturn(page);

        Page<Course> result = courseRepository.findByPublishedTrue(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertTrue(result.getContent().get(0).isPublished());
    }

    @Test
    void curso_tieneAtributosCorrectos() {
        assertEquals("Spring Boot desde cero", mockCourse.getTitle());
        assertEquals(49.99, mockCourse.getPrice());
        assertTrue(mockCourse.isPublished());
        assertNotNull(mockCourse.getInstructor());
        assertNotNull(mockCourse.getCategory());
    }

    @Test
    void guardarCurso_llamaAlRepositorio() {
        when(courseRepository.save(any(Course.class))).thenReturn(mockCourse);

        Course saved = courseRepository.save(mockCourse);

        assertNotNull(saved);
        assertEquals(mockCourse.getTitle(), saved.getTitle());
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void eliminarCurso_llamaAlRepositorio() {
        doNothing().when(courseRepository).deleteById(1L);

        courseRepository.deleteById(1L);

        verify(courseRepository, times(1)).deleteById(1L);
    }
}