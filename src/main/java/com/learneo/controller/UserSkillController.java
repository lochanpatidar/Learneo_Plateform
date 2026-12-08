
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

    // Add skill - supports old query parameter and new JSON body
    @PostMapping("/{userId}/{skillId}")
    public ResponseEntity<?> addUserSkill(
            @PathVariable Long userId,
            @PathVariable Long skillId,
            @RequestParam(value = "type", required = false) String skillType,
            @RequestBody(required = false) UserSkillRequest request) {

        try {
            if (request == null) {
                request = new UserSkillRequest();
            }

            if (request.getSkillType() == null) {
                request.setSkillType(skillType);
            }

            UserSkill saved = userSkillService.addUserSkill(
                    userId, skillId, request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new UserSkillResponse(saved));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all skills
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserSkills(
            @PathVariable Long userId) {

        try {
            List<UserSkillResponse> response =
                    userSkillService.getUserSkills(userId)
                    .stream()
                    .map(UserSkillResponse::new)
                    .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Get skills by type
    @GetMapping("/{userId}/type")
    public ResponseEntity<?> getUserSkillsByType(
            @PathVariable Long userId,
            @RequestParam("type") String skillType) {

        try {
            List<UserSkillResponse> response =
                    userSkillService.getUserSkillsByType(userId, skillType)
                    .stream()
                    .map(UserSkillResponse::new)
                    .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Update skill details
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUserSkill(
            @PathVariable Long id,
            @RequestBody UserSkillRequest request) {

        try {
            UserSkill updated =
                    userSkillService.updateUserSkill(id, request);

            return ResponseEntity.ok(
                    new UserSkillResponse(updated));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Delete skill
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserSkill(
            @PathVariable Long id) {

        try {
            userSkillService.deleteUserSkill(id);

            return ResponseEntity.ok(
                    "User skill deleted successfully!");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}
