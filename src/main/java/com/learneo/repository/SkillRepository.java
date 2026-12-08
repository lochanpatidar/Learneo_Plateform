package com.learneo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.learneo.entity.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Find skill by name
    Skill findByName(String name);

    // Check whether skill already exists
    boolean existsByName(String name);
}