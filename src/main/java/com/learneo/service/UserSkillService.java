package com.learneo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learneo.entity.User;
import com.learneo.entity.Skill;
import com.learneo.entity.UserSkill;
import com.learneo.repository.UserRepository;
import com.learneo.repository.SkillRepository;
import com.learneo.repository.UserSkillRepository;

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

    // Add skill to user
    public UserSkill addUserSkill(Long userId, Long skillId, String skillType) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Skill not found!"));

        if (!"TEACH".equals(skillType) && !"LEARN".equals(skillType)) {
            throw new RuntimeException("Skill type must be TEACH or LEARN!");
        }

        if (userSkillRepository.existsByUserIdAndSkillIdAndSkillType(
                userId, skillId, skillType)) {
            throw new RuntimeException("Skill already assigned!");
        }

        UserSkill userSkill = new UserSkill();
        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setSkillType(skillType);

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
    public List<UserSkill> getUserSkillsByType(Long userId, String skillType) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found!");
        }

        if (!"TEACH".equals(skillType) && !"LEARN".equals(skillType)) {
            throw new RuntimeException("Skill type must be TEACH or LEARN!");
        }

        return userSkillRepository.findByUserIdAndSkillType(userId, skillType);
    }

    // Delete user skill
    public void deleteUserSkill(Long id) {

        if (!userSkillRepository.existsById(id)) {
            throw new RuntimeException("User skill not found!");
        }

        userSkillRepository.deleteById(id);
    }
}