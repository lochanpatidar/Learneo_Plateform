package com.learneo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.learneo.entity.UserSkill;
import com.learneo.service.UserSkillService;

@RestController
@RequestMapping("/api/user-skills")
public class UserSkillController {

    private final UserSkillService userSkillService;

    public UserSkillController(UserSkillService userSkillService) {
        this.userSkillService = userSkillService;
    }

    // Add skill to user
    @PostMapping("/{userId}/{skillId}")
    public ResponseEntity<?> addUserSkill(
            @PathVariable("userId") Long userId,
            @PathVariable("skillId") Long skillId,
            @RequestParam("type") String skillType) {

        try {
            UserSkill userSkill =
                    userSkillService.addUserSkill(userId, skillId, skillType);

            return ResponseEntity.status(HttpStatus.CREATED).body(userSkill);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all user skills
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserSkills(
            @PathVariable("userId") Long userId) {

        try {
            List<UserSkill> skills = userSkillService.getUserSkills(userId);
            return ResponseEntity.ok(skills);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get skills by type
    @GetMapping("/{userId}/type")
    public ResponseEntity<?> getUserSkillsByType(
            @PathVariable("userId") Long userId,
            @RequestParam("type") String skillType) {

        try {
            return ResponseEntity.ok(
                    userSkillService.getUserSkillsByType(userId, skillType));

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
            return ResponseEntity.ok("User skill deleted successfully!");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}