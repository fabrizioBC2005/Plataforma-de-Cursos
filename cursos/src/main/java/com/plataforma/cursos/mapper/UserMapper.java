package com.plataforma.cursos.mapper;

import com.plataforma.cursos.dto.response.UserResponse;
import com.plataforma.cursos.entity.User;
import org.springframework.stereotype.Component;
import java.util.stream.Collectors;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .email(user.getEmail())
            .phone(user.getPhone())
            .enabled(user.isEnabled())
            .roles(user.getRoles().stream()
                .map(r -> r.getName().toString())
                .collect(Collectors.toSet()))
            .createdAt(user.getCreatedAt())
            .avatarUrl(user.getAvatarUrl())
            .profession(user.getProfession())
            .nationality(user.getNationality())
            .specialization(user.getSpecialization())
            .bio(user.getBio())
            .website(user.getWebsite())
            .linkedin(user.getLinkedin())
            .twitter(user.getTwitter())
            .age(user.getAge())
            .yearsOfExperience(user.getYearsOfExperience())
            .build();
    }
}