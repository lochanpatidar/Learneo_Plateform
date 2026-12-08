
package com.learneo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.learneo.dto.AdminUserResponse;
import com.learneo.service.AdminUserService;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<AdminUserResponse> getAllUsers() {
        return adminUserService.getAllUsers();
    }

    @GetMapping("/active")
    public List<AdminUserResponse> getActiveUsers() {
        return adminUserService.getActiveUsers();
    }

    @GetMapping("/inactive")
    public List<AdminUserResponse> getInactiveUsers() {
        return adminUserService.getInactiveUsers();
    }

    @PutMapping("/{userId}/status")
    public AdminUserResponse updateUserStatus(
            @PathVariable Long userId,
            @RequestParam Boolean active) {

        if (userId == null || userId <= 0 || active == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid user ID and active status are required"
            );
        }

        return adminUserService.updateUserStatus(userId, active);
    }
}
