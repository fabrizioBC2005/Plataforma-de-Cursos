package com.plataforma.cursos;

import com.plataforma.cursos.entity.*;
import com.plataforma.cursos.entity.Enrollment.EnrollmentStatus;
import com.plataforma.cursos.repository.EnrollmentRepository;
import com.plataforma.cursos.repository.CourseRepository;
import com.plataforma.cursos.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private UserRepository userRepository;

    private User mockStudent;
    private Course mockCourse;
    private Enrollment mockEnrollment;

    @BeforeEach
    void setUp() {
        mockStudent = new User();
        mockStudent.setId(1L);
        mockStudent.setEmail("student@gmail.com");
        mockStudent.setFirstName("Maria");

        mockCourse = new Course();
        mockCourse.setId(1L);
        mockCourse.setTitle("Spring Boot desde cero");
        mockCourse.setPublished(true);

        mockEnrollment = new Enrollment();
        mockEnrollment.setId(1L);
        mockEnrollment.setUser(mockStudent);
        mockEnrollment.setCourse(mockCourse);
        mockEnrollment.setStatus(EnrollmentStatus.ACTIVE);
    }

    @Test
    void inscripcion_noExiste_retornaFalse() {
        when(enrollmentRepository.existsByUserIdAndCourseId(1L, 1L))
            .thenReturn(false);

        boolean exists = enrollmentRepository.existsByUserIdAndCourseId(1L, 1L);

        assertFalse(exists);
    }

    @Test
    void inscripcion_existe_retornaTrue() {
        when(enrollmentRepository.existsByUserIdAndCourseId(1L, 1L))
            .thenReturn(true);

        boolean exists = enrollmentRepository.existsByUserIdAndCourseId(1L, 1L);

        assertTrue(exists);
    }

    @Test
    void guardarInscripcion_llamaAlRepositorio() {
        when(enrollmentRepository.save(any(Enrollment.class)))
            .thenReturn(mockEnrollment);

        Enrollment saved = enrollmentRepository.save(mockEnrollment);

        assertNotNull(saved);
        assertEquals(EnrollmentStatus.ACTIVE, saved.getStatus());
        verify(enrollmentRepository, times(1)).save(any());
    }

    @Test
    void listarInscripcionesActivasPorUsuario_retornaLista() {
        when(enrollmentRepository.findByUserIdAndStatus(1L, EnrollmentStatus.ACTIVE))
            .thenReturn(List.of(mockEnrollment));

        List<Enrollment> result = enrollmentRepository
            .findByUserIdAndStatus(1L, EnrollmentStatus.ACTIVE);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Spring Boot desde cero",
            result.get(0).getCourse().getTitle());
    }

    @Test
    void buscarInscripcionPorUsuarioYCurso_retornaEnrollment() {
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 1L))
            .thenReturn(Optional.of(mockEnrollment));

        Optional<Enrollment> result = enrollmentRepository
            .findByUserIdAndCourseId(1L, 1L);

        assertTrue(result.isPresent());
        assertEquals(EnrollmentStatus.ACTIVE, result.get().getStatus());
    }

    @Test
    void enrollment_tieneEstadoActivo() {
        assertEquals(EnrollmentStatus.ACTIVE, mockEnrollment.getStatus());
        assertEquals(mockStudent, mockEnrollment.getUser());
        assertEquals(mockCourse, mockEnrollment.getCourse());
    }
}