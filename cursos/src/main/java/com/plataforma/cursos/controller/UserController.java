package com.plataforma.cursos.controller;

import com.plataforma.cursos.entity.User;
import com.plataforma.cursos.exception.ResourceNotFoundException;
import com.plataforma.cursos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    private User getUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(buildProfile(user));
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        if (body.containsKey("firstName")) user.setFirstName(body.get("firstName"));
        if (body.containsKey("lastName")) user.setLastName(body.get("lastName"));
        if (body.containsKey("phone")) user.setPhone(body.get("phone"));
        if (body.containsKey("bio")) user.setBio(body.get("bio"));
        userRepository.save(user);
        return ResponseEntity.ok(buildProfile(user));
    }

    @PostMapping("/profile/avatar")
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        User user = getUser(userDetails);
        Path uploadPath = Paths.get("uploads");
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
        String originalName = Objects.requireNonNull(file.getOriginalFilename());
        String extension = originalName.substring(originalName.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + extension;
        Files.copy(file.getInputStream(), uploadPath.resolve(fileName),
            StandardCopyOption.REPLACE_EXISTING);
        user.setAvatarUrl("/uploads/" + fileName);
        userRepository.save(user);
        return ResponseEntity.ok(buildProfile(user));
    }

    private Map<String, Object> buildProfile(User user) {
        return Map.ofEntries(
            Map.entry("id", user.getId()),
            Map.entry("firstName", user.getFirstName()),
            Map.entry("lastName", user.getLastName()),
            Map.entry("email", user.getEmail()),
            Map.entry("phone", user.getPhone() != null ? user.getPhone() : ""),
            Map.entry("bio", user.getBio() != null ? user.getBio() : ""),
            Map.entry("avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "")
        );
    }
}