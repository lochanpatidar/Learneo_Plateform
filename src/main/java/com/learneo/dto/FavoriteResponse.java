
package com.learneo.dto;

import java.time.LocalDateTime;

public class FavoriteResponse {

    private Long id;
    private Long userId;
    private Long favoriteUserId;
    private String favoriteUserName;
    private String favoriteUserEmail;
    private String bio;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getFavoriteUserId() {
        return favoriteUserId;
    }

    public void setFavoriteUserId(Long favoriteUserId) {
        this.favoriteUserId = favoriteUserId;
    }

    public String getFavoriteUserName() {
        return favoriteUserName;
    }

    public void setFavoriteUserName(String favoriteUserName) {
        this.favoriteUserName = favoriteUserName;
    }

    public String getFavoriteUserEmail() {
        return favoriteUserEmail;
    }

    public void setFavoriteUserEmail(String favoriteUserEmail) {
        this.favoriteUserEmail = favoriteUserEmail;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
