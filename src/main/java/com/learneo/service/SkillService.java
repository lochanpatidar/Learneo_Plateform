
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

        if (skill.getName() == null || skill.getName().trim().isEmpty()) {
            throw new RuntimeException("Skill name is required!");
        }

        skill.setName(skill.getName().trim());

        if (skillRepository.existsByName(skill.getName())) {
            throw new ResourceAlreadyExistsException(
                "Skill already exists!"
            );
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
            .orElseThrow(() -> new RuntimeException("Skill not found!"));
    }

    // Search exact skill name
    public Skill getSkillByName(String name) {

        Skill skill = skillRepository.findByName(name.trim());

        if (skill == null) {
            throw new RuntimeException("Skill not found!");
        }

        return skill;
    }

    // Search skills by partial name
    public List<Skill> searchSkills(String name) {
        return skillRepository.findByNameContainingIgnoreCase(name.trim());
    }

    // Filter skills by category
    public List<Skill> getSkillsByCategory(String category) {
        return skillRepository.findByCategoryIgnoreCase(category.trim());
    }

    // Search skills by name and category
    public List<Skill> searchByCategoryAndName(
            String category, String name) {

        return skillRepository
            .findByCategoryIgnoreCaseAndNameContainingIgnoreCase(
                category.trim(), name.trim()
            );
    }

    // Update skill
    public Skill updateSkill(Long id, Skill updatedSkill) {

        Skill existingSkill = getSkillById(id);

        if (updatedSkill.getName() == null ||
                updatedSkill.getName().trim().isEmpty()) {
            throw new RuntimeException("Skill name is required!");
        }

        String newName = updatedSkill.getName().trim();

        Skill duplicate = skillRepository.findByName(newName);

        if (duplicate != null && !duplicate.getId().equals(id)) {
            throw new ResourceAlreadyExistsException(
                "Skill name already exists!"
            );
        }

        existingSkill.setName(newName);
        existingSkill.setDescription(updatedSkill.getDescription());
        existingSkill.setCategory(updatedSkill.getCategory());

        return skillRepository.save(existingSkill);
    }

    // Delete skill
    public void deleteSkill(Long id) {

        if (!skillRepository.existsById(id)) {
            throw new RuntimeException("Skill not found!");
        }

        skillRepository.deleteById(id);
    }
}
