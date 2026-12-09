
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.learneo.entity.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    Skill findByName(String name);

    boolean existsByName(String name);

    // Search skills by partial name
    List<Skill> findByNameContainingIgnoreCase(String name);

    // Filter skills by category
    List<Skill> findByCategoryIgnoreCase(String category);

    // Search skills by category and name
    List<Skill> findByCategoryIgnoreCaseAndNameContainingIgnoreCase(
        String category, String name
    );
}
