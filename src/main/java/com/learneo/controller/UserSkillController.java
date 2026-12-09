
package com.learneo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.UserSkillRequest;
import com.learneo.dto.UserSkillResponse;
import com.learneo.entity.UserSkill;
import com.learneo.service.UserSkillService;

@RestController
@RequestMapping("/api/user-skills")
public class UserSkillController {

    private final UserSkillService userSkillService;

    public UserSkillController(UserSkillService userSkillService) {
        this.userSkillService = userSkillService;
    }

    // Add skill for a user
    @PostMapping("/{userId}/{skillId}")
    public ResponseEntity<?> addUserSkill(
            @PathVariable("userId") Long userId,
            @PathVariable("skillId") Long skillId,
            @RequestParam(value = "type", required = false) String type,
            @RequestBody UserSkillRequest request) {

        try {
            UserSkill savedSkill =
                    userSkillService.addUserSkill(
                            userId, skillId, request, type);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new UserSkillResponse(savedSkill));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all skills of a user
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserSkills(
            @PathVariable("userId") Long userId) {

        try {
            List<UserSkillResponse> response =
                    userSkillService.getUserSkills(userId)
                            .stream()
                            .map(UserSkillResponse::new)
                            .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get user skills by type
    @GetMapping("/{userId}/type")
    public ResponseEntity<?> getUserSkillsByType(
            @PathVariable("userId") Long userId,
            @RequestParam("type") String type) {

        try {
            List<UserSkillResponse> response =
                    userSkillService.getUserSkillsByType(userId, type)
                            .stream()
                            .map(UserSkillResponse::new)
                            .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all teachers
    @GetMapping("/teachers")
    public ResponseEntity<?> getAllTeachingSkills() {

        try {
            List<UserSkillResponse> response =
                    userSkillService.getAllTeachingSkills()
                            .stream()
                            .map(UserSkillResponse::new)
                            .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all learners
    @GetMapping("/learners")
    public ResponseEntity<?> getAllLearningSkills() {

        try {
            List<UserSkillResponse> response =
                    userSkillService.getAllLearningSkills()
                            .stream()
                            .map(UserSkillResponse::new)
                            .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Update user skill
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUserSkill(
            @PathVariable("id") Long id,
            @RequestBody UserSkillRequest request) {

        try {
            UserSkill updatedSkill =
                    userSkillService.updateUserSkill(id, request);

            return ResponseEntity.ok(
                    new UserSkillResponse(updatedSkill));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Delete user skill
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserSkill(
            @PathVariable("id") Long id) {

        try {
            userSkillService.deleteUserSkill(id);

            return ResponseEntity.ok(
                    "User skill deleted successfully.");

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
