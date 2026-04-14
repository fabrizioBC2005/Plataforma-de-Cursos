package com.plataforma.cursos.service;

import com.plataforma.cursos.dto.response.UserResponse;
import java.util.List;

public interface UserService {
    UserResponse findById(Long id);
    UserResponse findByEmail(String email);
    List<UserResponse> findAll();
    List<UserResponse> searchUsers(String keyword);
    void enableUser(Long id);
    void disableUser(Long id);
    void deleteUser(Long id);
}