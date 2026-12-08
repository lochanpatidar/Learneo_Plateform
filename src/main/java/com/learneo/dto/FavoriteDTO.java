
package com.learneo.dto;

public class FavoriteDTO {

    private Long userId;
    private Long favoriteUserId;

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
}
