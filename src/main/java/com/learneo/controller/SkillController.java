
package com.learneo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.learneo.entity.Skill;
import com.learneo.service.SkillService;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    // Add Skill
    @PostMapping
    public ResponseEntity<?> addSkill(@RequestBody Skill skill) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(skillService.addSkill(skill));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get All Skills
    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    // Get Skill By ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getSkillById(
            @PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(skillService.getSkillById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Exact Search By Name
    @GetMapping("/search")
    public ResponseEntity<?> getSkillByName(
            @RequestParam("name") String name) {
        try {
            return ResponseEntity.ok(skillService.getSkillByName(name));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Partial Search
    @GetMapping("/search-list")
    public ResponseEntity<?> searchSkills(
            @RequestParam("name") String name) {
        return ResponseEntity.ok(skillService.searchSkills(name));
    }

    // Filter By Category
    @GetMapping("/category")
    public ResponseEntity<?> getSkillsByCategory(
            @RequestParam("category") String category) {
        return ResponseEntity.ok(
                skillService.getSkillsByCategory(category));
    }

    // Search By Category And Name
    @GetMapping("/filter")
    public ResponseEntity<?> filterSkills(
            @RequestParam("category") String category,
            @RequestParam("name") String name) {
        return ResponseEntity.ok(
                skillService.searchByCategoryAndName(category, name));
    }

    // Update Skill
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSkill(
            @PathVariable("id") Long id,
            @RequestBody Skill skill) {
        try {
            return ResponseEntity.ok(
                    skillService.updateSkill(id, skill));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Delete Skill
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSkill(
            @PathVariable("id") Long id) {
        try {
            skillService.deleteSkill(id);
            return ResponseEntity.ok("Skill deleted successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}
