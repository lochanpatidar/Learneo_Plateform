
package com.learneo.dto;

import com.learneo.entity.UserSkill;

public class UserSkillResponse {

    private Long id;
    private SkillInfo skill;
    private String skillType;
    private String skillLevel;
    private String description;
    private Double hourlyPrice;
    private Integer experience;

    public UserSkillResponse(UserSkill userSkill) {
        this.id = userSkill.getId();

        if (userSkill.getSkill() != null) {
            this.skill = new SkillInfo(
                userSkill.getSkill().getId(),
                userSkill.getSkill().getName(),
                userSkill.getSkill().getDescription()
            );
        }

        this.skillType = userSkill.getSkillType();
        this.skillLevel = userSkill.getSkillLevel();
        this.description = userSkill.getDescription();
        this.hourlyPrice = userSkill.getHourlyPrice();
        this.experience = userSkill.getExperience();
    }

    public Long getId() {
        return id;
    }

    public SkillInfo getSkill() {
        return skill;
    }

    public String getSkillType() {
        return skillType;
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public String getDescription() {
        return description;
    }

    public Double getHourlyPrice() {
        return hourlyPrice;
    }

    public Integer getExperience() {
        return experience;
    }

    public static class SkillInfo {
        private Long id;
        private String name;
        private String description;

        public SkillInfo(Long id, String name, String description) {
            this.id = id;
            this.name = name;
            this.description = description;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }
    }
}
