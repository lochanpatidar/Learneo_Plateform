
package com.learneo.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.learneo.entity.User;
import com.learneo.repository.UserRepository;
import com.learneo.exception.ResourceAlreadyExistsException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register User
    public User registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    "Email already registered!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Always assign normal USER role during registration
        user.setRole("USER");
        user.setActive(true);

        return userRepository.save(user);
    }

    // Login User
    public User loginUser(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Email not found!"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password!");
        }

        if (Boolean.FALSE.equals(user.getActive())) {
            throw new RuntimeException(
                    "Your account is deactivated!");
        }

        return user;
    }

    // Get User Profile
    public User getUserProfile(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found!"));
    }

    // Update User Profile
    public User updateUserProfile(Long id, User updatedUser) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found!"));

        existingUser.setName(updatedUser.getName());
        existingUser.setBio(updatedUser.getBio());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setProfilePhoto(updatedUser.getProfilePhoto());

        return userRepository.save(existingUser);
    }
}
