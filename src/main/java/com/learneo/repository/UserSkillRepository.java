
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.UserSkill;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    List<UserSkill> findByUserId(Long userId);

    List<UserSkill> findByUserIdAndSkillType(Long userId, String skillType);

    boolean existsByUserIdAndSkillIdAndSkillType(
            Long userId, Long skillId, String skillType);

    // Fetch TEACH skills from all users
    List<UserSkill> findBySkillType(String skillType);
}
