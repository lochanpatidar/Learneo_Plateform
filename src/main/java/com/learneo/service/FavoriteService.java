
package com.learneo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.FavoriteDTO;
import com.learneo.dto.FavoriteResponse;
import com.learneo.entity.Favorite;
import com.learneo.entity.User;
import com.learneo.exception.ResourceAlreadyExistsException;
import com.learneo.repository.FavoriteRepository;
import com.learneo.repository.UserRepository;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            UserRepository userRepository) {

        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
    }

    // Find authenticated user using JWT username/email
    private User getAuthenticatedUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Add favorite
    @Transactional
    public FavoriteResponse addFavorite(
            FavoriteDTO dto, String authenticatedEmail) {

        if (dto == null || dto.getFavoriteUserId() == null) {
            throw new IllegalArgumentException(
                    "Favorite user ID is required");
        }

        User user = getAuthenticatedUser(authenticatedEmail);

        // Do not trust userId coming from DTO
        if (dto.getUserId() != null
                && !dto.getUserId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You cannot add favorites for another user");
        }

        User favoriteUser = userRepository
                .findById(dto.getFavoriteUserId())
                .orElseThrow(() ->
                        new RuntimeException("Favorite user not found"));

        if (user.getId().equals(favoriteUser.getId())) {
            throw new IllegalArgumentException(
                    "You cannot add yourself as favorite");
        }

        if (favoriteRepository.existsByUserIdAndFavoriteUserId(
                user.getId(), favoriteUser.getId())) {

            throw new ResourceAlreadyExistsException(
                    "User is already in your favorites");
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setFavoriteUser(favoriteUser);

        return convertToResponse(
                favoriteRepository.save(favorite));
    }

    // Get authenticated user's favorite list
    @Transactional(readOnly = true)
    public List<FavoriteResponse> getFavorites(String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        return favoriteRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Remove favorite
    @Transactional
    public String removeFavorite(
            Long favoriteUserId, String authenticatedEmail) {

        if (favoriteUserId == null) {
            throw new IllegalArgumentException(
                    "Favorite user ID is required");
        }

        User user = getAuthenticatedUser(authenticatedEmail);

        Favorite favorite = favoriteRepository
                .findByUserIdAndFavoriteUserId(
                        user.getId(), favoriteUserId)
                .orElseThrow(() ->
                        new RuntimeException("Favorite not found"));

        favoriteRepository.delete(favorite);

        return "Favorite removed successfully";
    }

    // Convert entity to response
    private FavoriteResponse convertToResponse(Favorite favorite) {

        FavoriteResponse response = new FavoriteResponse();

        response.setId(favorite.getId());
        response.setUserId(favorite.getUser().getId());
        response.setFavoriteUserId(favorite.getFavoriteUser().getId());
        response.setFavoriteUserName(favorite.getFavoriteUser().getName());
        response.setFavoriteUserEmail(favorite.getFavoriteUser().getEmail());
        response.setBio(favorite.getFavoriteUser().getBio());
        response.setCreatedAt(favorite.getCreatedAt());

        return response;
    }
}
