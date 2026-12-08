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

    // Add Skill API
    @PostMapping
    public ResponseEntity<?> addSkill(@RequestBody Skill skill) {
        try {
            Skill savedSkill = skillService.addSkill(skill);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSkill);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get All Skills API
    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    // Get Skill By ID API
    @GetMapping("/{id}")
    public ResponseEntity<?> getSkillById(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(skillService.getSkillById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Search Skill By Name API
    @GetMapping("/search")
    public ResponseEntity<?> getSkillByName(@RequestParam("name") String name) {
        try {
            return ResponseEntity.ok(skillService.getSkillByName(name));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Delete Skill API
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSkill(@PathVariable("id") Long id) {
        try {
            skillService.deleteSkill(id);
            return ResponseEntity.ok("Skill deleted successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}