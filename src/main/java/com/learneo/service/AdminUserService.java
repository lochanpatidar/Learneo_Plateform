
package com.learneo.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.AdminUserResponse;
import com.learneo.entity.User;
import com.learneo.repository.UserRepository;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private void checkAdmin() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"))) {
            throw new AccessDeniedException("Admin access required");
        }
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {
        checkAdmin();

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getActiveUsers() {
        checkAdmin();

        return userRepository.findByActiveOrderByCreatedAtDesc(true)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getInactiveUsers() {
        checkAdmin();

        return userRepository.findByActiveOrderByCreatedAtDesc(false)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public AdminUserResponse updateUserStatus(Long userId, Boolean active) {
        checkAdmin();

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        if (active == null) {
            throw new IllegalArgumentException("Account status is required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setActive(active);

        return convertToResponse(userRepository.save(user));
    }

    private AdminUserResponse convertToResponse(User user) {
        AdminUserResponse response = new AdminUserResponse();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setBio(user.getBio());
        response.setPhone(user.getPhone());
        response.setActive(user.getActive());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }
}
