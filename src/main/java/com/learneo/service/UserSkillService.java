
package com.learneo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.UserSkillRequest;
import com.learneo.entity.Skill;
import com.learneo.entity.User;
import com.learneo.entity.UserSkill;
import com.learneo.exception.ResourceAlreadyExistsException;
import com.learneo.repository.SkillRepository;
import com.learneo.repository.UserRepository;
import com.learneo.repository.UserSkillRepository;

@Service
@Transactional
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

    // Add user skill
    public UserSkill addUserSkill(
            Long userId,
            Long skillId,
            UserSkillRequest request,
            String type) {

        if (request == null) {
            throw new IllegalArgumentException("Skill details are required.");
        }

        String skillType = request.getSkillType();

        if (skillType == null || skillType.isBlank()) {
            skillType = type;
        }

        validateSkillType(skillType);
        validateSkillDetails(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + userId));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found with ID: " + skillId));

        if (userSkillRepository.existsByUserIdAndSkillIdAndSkillType(
                userId, skillId, skillType)) {

            throw new ResourceAlreadyExistsException(
                    "This skill is already added by the user.");
        }

        UserSkill userSkill = new UserSkill();

        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setSkillType(skillType.toUpperCase());
        userSkill.setSkillLevel(request.getSkillLevel());
        userSkill.setDescription(request.getDescription());
        userSkill.setHourlyPrice(request.getHourlyPrice());
        userSkill.setExperience(request.getExperience());

        return userSkillRepository.save(userSkill);
    }

    // Add skill using only skill type
    public UserSkill addUserSkill(
            Long userId,
            Long skillId,
            String skillType) {

        validateSkillType(skillType);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + userId));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found with ID: " + skillId));

        if (userSkillRepository.existsByUserIdAndSkillIdAndSkillType(
                userId, skillId, skillType.toUpperCase())) {

            throw new ResourceAlreadyExistsException(
                    "This skill is already added by the user.");
        }

        UserSkill userSkill = new UserSkill();

        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setSkillType(skillType.toUpperCase());

        return userSkillRepository.save(userSkill);
    }

    // Get all skills of a particular user
    @Transactional(readOnly = true)
    public List<UserSkill> getUserSkills(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found with ID: " + userId);
        }

        return userSkillRepository.findByUserId(userId);
    }

    // Get skills of a user by type
    @Transactional(readOnly = true)
    public List<UserSkill> getUserSkillsByType(
            Long userId,
            String skillType) {

        validateSkillType(skillType);

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found with ID: " + userId);
        }

        return userSkillRepository.findByUserIdAndSkillType(
                userId, skillType.toUpperCase());
    }

    // Get all teaching skills from all users
    @Transactional(readOnly = true)
    public List<UserSkill> getAllTeachingSkills() {

        return userSkillRepository.findBySkillType("TEACH");
    }

    // Get all learning skills from all users
    @Transactional(readOnly = true)
    public List<UserSkill> getAllLearningSkills() {

        return userSkillRepository.findBySkillType("LEARN");
    }

    // Update user skill
    public UserSkill updateUserSkill(
            Long id,
            UserSkillRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Skill details are required.");
        }

        validateSkillDetails(request);

        UserSkill userSkill = userSkillRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User skill not found with ID: " + id));

        if (request.getSkillLevel() != null) {
            userSkill.setSkillLevel(request.getSkillLevel());
        }

        if (request.getDescription() != null) {
            userSkill.setDescription(request.getDescription());
        }

        if (request.getHourlyPrice() != null) {
            userSkill.setHourlyPrice(request.getHourlyPrice());
        }

        if (request.getExperience() != null) {
            userSkill.setExperience(request.getExperience());
        }

        return userSkillRepository.save(userSkill);
    }

    // Delete user skill
    public void deleteUserSkill(Long id) {

        UserSkill userSkill = userSkillRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User skill not found with ID: " + id));

        userSkillRepository.delete(userSkill);
    }

    // Validate skill type
    private void validateSkillType(String skillType) {

        if (skillType == null ||
                (!skillType.equalsIgnoreCase("TEACH")
                && !skillType.equalsIgnoreCase("LEARN"))) {

            throw new IllegalArgumentException(
                    "Skill type must be TEACH or LEARN.");
        }
    }

    // Validate price and experience
    private void validateSkillDetails(UserSkillRequest request) {

        if (request.getHourlyPrice() != null
                && request.getHourlyPrice() < 0) {

            throw new IllegalArgumentException(
                    "Hourly price cannot be negative.");
        }

        if (request.getExperience() != null
                && request.getExperience() < 0) {

            throw new IllegalArgumentException(
                    "Experience cannot be negative.");
        }
    }
}
