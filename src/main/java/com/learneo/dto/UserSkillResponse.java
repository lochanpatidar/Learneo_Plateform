
package com.learneo.dto;

import com.learneo.entity.UserSkill;

public class UserSkillResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String userBio;
    private String userPhoto;

    private SkillInfo skill;

    private String skillType;
    private String skillLevel;
    private String description;
    private Double hourlyPrice;
    private Integer experience;

    public UserSkillResponse(UserSkill userSkill) {

        this.id = userSkill.getId();

        if (userSkill.getUser() != null) {
            this.userId = userSkill.getUser().getId();
            this.userName = userSkill.getUser().getName();
            this.userBio = userSkill.getUser().getBio();
            this.userPhoto = userSkill.getUser().getProfilePhoto();
        }

        if (userSkill.getSkill() != null) {
            this.skill = new SkillInfo(
                userSkill.getSkill().getId(),
                userSkill.getSkill().getName(),
                userSkill.getSkill().getDescription(),
                userSkill.getSkill().getCategory()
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

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserBio() {
        return userBio;
    }

    public String getUserPhoto() {
        return userPhoto;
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
        private String category;

        public SkillInfo(Long id, String name, String description, String category) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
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

        public String getCategory() {
            return category;
        }
    }
}
