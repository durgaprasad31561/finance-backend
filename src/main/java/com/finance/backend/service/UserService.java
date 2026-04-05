package com.finance.backend.service;

import com.finance.backend.dto.request.UserCreateRequest;
import com.finance.backend.dto.response.UserResponse;
import com.finance.backend.entity.User;
import com.finance.backend.enums.UserStatus;
import com.finance.backend.exception.DuplicateResourceException;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ── List all ───────────────────────────────────────────────────────────────
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // ── Get by id ──────────────────────────────────────────────────────────────
    public UserResponse getUserById(Long id) {
        return toResponse(findOrThrow(id));
    }

    // ── Create ─────────────────────────────────────────────────────────────────
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(request.getStatus() != null ? request.getStatus() : UserStatus.ACTIVE)
                .build();

        User saved = userRepository.save(user);
        log.info("ADMIN created user '{}'", saved.getEmail());
        return toResponse(saved);
    }

    // ── Update ─────────────────────────────────────────────────────────────────
    @Transactional
    public UserResponse updateUser(Long id, UserCreateRequest request) {
        User user = findOrThrow(id);

        // If email changed, check uniqueness
        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        return toResponse(userRepository.save(user));
    }

    // ── Delete ─────────────────────────────────────────────────────────────────
    @Transactional
    public void deleteUser(Long id) {
        User user = findOrThrow(id);
        userRepository.delete(user);
        log.info("ADMIN deleted user '{}'", user.getEmail());
    }

    // ── Toggle status ──────────────────────────────────────────────────────────
    @Transactional
    public UserResponse updateStatus(Long id, UserStatus status) {
        User user = findOrThrow(id);
        user.setStatus(status);
        return toResponse(userRepository.save(user));
    }

    // ── Helpers ────────────────────────────────────────────────────────────────
    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
