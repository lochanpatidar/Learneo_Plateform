
package com.learneo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.FavoriteDTO;
import com.learneo.dto.FavoriteResponse;
import com.learneo.service.FavoriteService;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // Add favorite for logged-in user
    @PostMapping
    public FavoriteResponse addFavorite(
            @RequestBody FavoriteDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        return favoriteService.addFavorite(
                dto, userDetails.getUsername());
    }

    // Get logged-in user's favorites
    @GetMapping
    public List<FavoriteResponse> getFavorites(
            @AuthenticationPrincipal UserDetails userDetails) {

        return favoriteService.getFavorites(
                userDetails.getUsername());
    }

    // Remove a user from logged-in user's favorites
    @DeleteMapping("/{favoriteUserId}")
    public String removeFavorite(
            @PathVariable Long favoriteUserId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return favoriteService.removeFavorite(
                favoriteUserId, userDetails.getUsername());
    }
}
