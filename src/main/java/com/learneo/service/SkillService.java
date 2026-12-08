
package com.learneo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learneo.entity.Skill;
import com.learneo.repository.SkillRepository;
import com.learneo.exception.ResourceAlreadyExistsException;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    // Add new skill
    public Skill addSkill(Skill skill) {

        if (skillRepository.existsByName(skill.getName())) {
            throw new ResourceAlreadyExistsException(
                    "Skill already exists!");
        }

        return skillRepository.save(skill);
    }

    // Get all skills
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    // Get skill by ID
    public Skill getSkillById(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found!"));
    }

    // Search skill by name
    public Skill getSkillByName(String name) {

        Skill skill = skillRepository.findByName(name);

        if (skill == null) {
            throw new RuntimeException("Skill not found!");
        }

        return skill;
    }

    // Delete skill
    public void deleteSkill(Long id) {

        if (!skillRepository.existsById(id)) {
            throw new RuntimeException("Skill not found!");
        }

        skillRepository.deleteById(id);
    }
}
