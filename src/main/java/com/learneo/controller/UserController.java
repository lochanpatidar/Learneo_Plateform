
package com.learneo.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import com.learneo.entity.User;
import com.learneo.service.UserService;
import com.learneo.dto.LoginRequest;
import com.learneo.dto.LoginResponse;
import com.learneo.security.JwtService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    // Register User
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {

        User savedUser = userService.registerUser(user);
        savedUser.setPassword(null);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedUser);
    }

    // Login User
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody LoginRequest loginRequest) {

        // Validate request
        if (loginRequest == null
                || loginRequest.getEmail() == null
                || loginRequest.getEmail().isBlank()
                || loginRequest.getPassword() == null
                || loginRequest.getPassword().isBlank()) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Email and password are required");
        }

        try {

            User user = userService.loginUser(
                    loginRequest.getEmail().trim(),
                    loginRequest.getPassword()
            );

            String token = jwtService.generateToken(user);

            LoginResponse response = new LoginResponse(
                    token,
                    user.getId(),
                    user.getName(),
                    user.getEmail()
            );

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }
    }

    // Get User Profile
    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getUserProfile(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.getUserProfile(id);

        if (!user.getEmail().equals(userDetails.getUsername())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot access another user's profile");
        }

        user.setPassword(null);

        return ResponseEntity.ok(user);
    }

    // Update User Profile
    @PutMapping("/profile/{id}")
    public ResponseEntity<?> updateUserProfile(
            @PathVariable("id") Long id,
            @RequestBody User updatedUser,
            @AuthenticationPrincipal UserDetails userDetails) {

        User existingUser = userService.getUserProfile(id);

        if (!existingUser.getEmail().equals(userDetails.getUsername())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot update another user's profile");
        }

        User user = userService.updateUserProfile(id, updatedUser);

        user.setPassword(null);

        return ResponseEntity.ok(user);
    }

}
