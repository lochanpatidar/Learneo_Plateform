
package com.learneo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.UserSkillRequest;
import com.learneo.entity.User;
import com.learneo.entity.Skill;
import com.learneo.entity.UserSkill;
import com.learneo.repository.UserRepository;
import com.learneo.repository.SkillRepository;
import com.learneo.repository.UserSkillRepository;
import com.learneo.exception.ResourceAlreadyExistsException;

@Service
public class UserSkillService {

    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public UserSkillService(
            UserSkillRepository userSkillRepository,
            UserRepository userRepository,
            SkillRepository skillRepository) {

        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    // Existing API support
    public UserSkill addUserSkill(
            Long userId, Long skillId, String skillType) {

        UserSkillRequest request = new UserSkillRequest();
        request.setSkillType(skillType);

        return addUserSkill(userId, skillId, request);
    }

    // Add skill with complete details
    public UserSkill addUserSkill(
            Long userId, Long skillId, UserSkillRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found!"));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found!"));

        String skillType = validateType(request.getSkillType());

        if (userSkillRepository.existsByUserIdAndSkillIdAndSkillType(
                userId, skillId, skillType)) {

            throw new ResourceAlreadyExistsException(
                    "Skill already assigned!");
        }

        UserSkill userSkill = new UserSkill();

        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setSkillType(skillType);
        applyDetails(userSkill, request);

        return userSkillRepository.save(userSkill);
    }

    // Get all skills of a user
    public List<UserSkill> getUserSkills(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found!");
        }

        return userSkillRepository.findByUserId(userId);
    }

    // Get skills by type
    public List<UserSkill> getUserSkillsByType(
            Long userId, String skillType) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found!");
        }

        skillType = validateType(skillType);

        return userSkillRepository.findByUserIdAndSkillType(
                userId, skillType);
    }

    // Update skill details
    @Transactional
    public UserSkill updateUserSkill(Long id, UserSkillRequest request) {

        UserSkill userSkill = userSkillRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User skill not found!"));

        if (request.getSkillType() != null
                && !request.getSkillType().isBlank()) {
            userSkill.setSkillType(validateType(request.getSkillType()));
        }

        applyDetails(userSkill, request);

        return userSkillRepository.save(userSkill);
    }

    // Reusable field validation and update
    private void applyDetails(
            UserSkill userSkill, UserSkillRequest request) {

        if (request.getSkillLevel() != null) {
            userSkill.setSkillLevel(request.getSkillLevel());
        }

        if (request.getDescription() != null) {
            userSkill.setDescription(request.getDescription());
        }

        if (request.getHourlyPrice() != null) {
            if (request.getHourlyPrice() < 0) {
                throw new RuntimeException(
                        "Hourly price cannot be negative!");
            }
            userSkill.setHourlyPrice(request.getHourlyPrice());
        }

        if (request.getExperience() != null) {
            if (request.getExperience() < 0) {
                throw new RuntimeException(
                        "Experience cannot be negative!");
            }
            userSkill.setExperience(request.getExperience());
        }
    }

    private String validateType(String skillType) {

        if (skillType == null) {
            throw new RuntimeException(
                    "Skill type must be TEACH or LEARN!");
        }

        skillType = skillType.trim().toUpperCase();

        if (!"TEACH".equals(skillType)
                && !"LEARN".equals(skillType)) {
            throw new RuntimeException(
                    "Skill type must be TEACH or LEARN!");
        }

        return skillType;
    }

    // Delete user skill
    public void deleteUserSkill(Long id) {

        if (!userSkillRepository.existsById(id)) {
            throw new RuntimeException("User skill not found!");
        }

        userSkillRepository.deleteById(id);
    }
}
