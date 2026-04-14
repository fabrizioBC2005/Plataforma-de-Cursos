package com.plataforma.cursos.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private boolean enabled;
    private Set<String> roles;
    private LocalDateTime createdAt;
    private String avatarUrl;
    private String profession;
    private String nationality;
    private String specialization;
    private String bio;
    private String website;
    private String linkedin;
    private String twitter;
    private Integer age;
    private Integer yearsOfExperience;
}