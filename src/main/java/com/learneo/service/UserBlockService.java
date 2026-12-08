
package com.learneo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learneo.entity.User;
import com.learneo.entity.UserBlock;
import com.learneo.exception.ResourceAlreadyExistsException;
import com.learneo.repository.UserBlockRepository;
import com.learneo.repository.UserRepository;

@Service
public class UserBlockService {

    private final UserBlockRepository blockRepository;
    private final UserRepository userRepository;

    public UserBlockService(
            UserBlockRepository blockRepository,
            UserRepository userRepository) {

        this.blockRepository = blockRepository;
        this.userRepository = userRepository;
    }

    // Get authenticated user
    private User getAuthenticatedUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Block a user
    public String blockUser(
            Long blockedUserId,
            String authenticatedEmail) {

        if (blockedUserId == null) {
            throw new IllegalArgumentException(
                    "Target user ID is required");
        }

        User blocker = getAuthenticatedUser(authenticatedEmail);

        if (blocker.getId().equals(blockedUserId)) {
            throw new IllegalArgumentException(
                    "You cannot block yourself");
        }

        User blockedUser = userRepository.findById(blockedUserId)
                .orElseThrow(() ->
                        new RuntimeException("Target user not found"));

        if (blockRepository.existsByBlockerIdAndBlockedUserId(
                blocker.getId(), blockedUserId)) {

            throw new ResourceAlreadyExistsException(
                    "User is already blocked");
        }

        UserBlock block = new UserBlock();
        block.setBlocker(blocker);
        block.setBlockedUser(blockedUser);

        blockRepository.save(block);

        return "User blocked successfully";
    }

    // Get blocked users of authenticated user
    public List<Long> getBlockedUsers(String authenticatedEmail) {

        User blocker = getAuthenticatedUser(authenticatedEmail);

        return blockRepository
                .findByBlockerIdOrderByCreatedAtDesc(blocker.getId())
                .stream()
                .map(block -> block.getBlockedUser().getId())
                .toList();
    }

    // Unblock a user
    public String unblockUser(
            Long blockedUserId,
            String authenticatedEmail) {

        if (blockedUserId == null) {
            throw new IllegalArgumentException(
                    "Target user ID is required");
        }

        User blocker = getAuthenticatedUser(authenticatedEmail);

        UserBlock block = blockRepository
                .findByBlockerIdAndBlockedUserId(
                        blocker.getId(), blockedUserId)
                .orElseThrow(() ->
                        new RuntimeException("Block record not found"));

        blockRepository.delete(block);

        return "User unblocked successfully";
    }
}
