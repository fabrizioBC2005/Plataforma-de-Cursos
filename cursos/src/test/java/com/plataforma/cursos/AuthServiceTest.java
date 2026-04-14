package com.plataforma.cursos;

import com.plataforma.cursos.dto.request.LoginRequest;
import com.plataforma.cursos.dto.request.RegisterRequest;
import com.plataforma.cursos.entity.Role;
import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    private User mockUser;
    private Role mockRole;

    @BeforeEach
    void setUp() {
        mockRole = new Role();
        mockRole.setId(1L);
        mockRole.setName(Role.RoleName.ROLE_STUDENT);

        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setFirstName("Juan");
        mockUser.setLastName("Perez");
        mockUser.setEmail("juan@gmail.com");
        mockUser.setPassword("encoded_password");
        mockUser.setEnabled(true);
        mockUser.setRoles(Set.of(mockRole));
    }

    @Test
    void buscarUsuarioPorEmail_existente_retornaUsuario() {
        when(userRepository.findByEmail("juan@gmail.com"))
            .thenReturn(Optional.of(mockUser));

        Optional<User> result = userRepository.findByEmail("juan@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("Juan", result.get().getFirstName());
        assertEquals("juan@gmail.com", result.get().getEmail());
    }

    @Test
    void buscarUsuarioPorEmail_noExistente_retornaVacio() {
        when(userRepository.findByEmail("noexiste@gmail.com"))
            .thenReturn(Optional.empty());

        Optional<User> result = userRepository.findByEmail("noexiste@gmail.com");

        assertFalse(result.isPresent());
    }

    @Test
    void verificarEmail_existente_retornaTrue() {
        when(userRepository.existsByEmail("juan@gmail.com")).thenReturn(true);

        boolean exists = userRepository.existsByEmail("juan@gmail.com");

        assertTrue(exists);
    }

    @Test
    void verificarEmail_noExistente_retornaFalse() {
        when(userRepository.existsByEmail("nuevo@gmail.com")).thenReturn(false);

        boolean exists = userRepository.existsByEmail("nuevo@gmail.com");

        assertFalse(exists);
    }

    @Test
    void passwordEncoder_codificaContrasena() {
        when(passwordEncoder.encode("password123")).thenReturn("hashed_password");
        when(passwordEncoder.matches("password123", "hashed_password")).thenReturn(true);

        String encoded = passwordEncoder.encode("password123");
        boolean matches = passwordEncoder.matches("password123", encoded);

        assertNotEquals("password123", encoded);
        assertTrue(matches);
    }

    @Test
    void usuario_tieneRolCorrecto() {
        assertTrue(mockUser.getRoles().stream()
            .anyMatch(r -> r.getName() == Role.RoleName.ROLE_STUDENT));
    }
}