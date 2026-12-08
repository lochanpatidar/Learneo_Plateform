
package com.learneo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.learneo.service.UserBlockService;

@RestController
@RequestMapping("/api/blocks")
public class UserBlockController {

    private final UserBlockService blockService;

    public UserBlockController(UserBlockService blockService) {
        this.blockService = blockService;
    }

    // Block a user
    @PostMapping("/{blockedUserId}")
    public ResponseEntity<String> blockUser(
            @PathVariable Long blockedUserId,
            Authentication authentication) {

        return ResponseEntity.ok(
                blockService.blockUser(
                        blockedUserId,
                        authentication.getName()));
    }

    // Get my blocked users
    @GetMapping("/my")
    public ResponseEntity<List<Long>> getBlockedUsers(
            Authentication authentication) {

        return ResponseEntity.ok(
                blockService.getBlockedUsers(
                        authentication.getName()));
    }

    // Unblock a user
    @DeleteMapping("/{blockedUserId}")
    public ResponseEntity<String> unblockUser(
            @PathVariable Long blockedUserId,
            Authentication authentication) {

        return ResponseEntity.ok(
                blockService.unblockUser(
                        blockedUserId,
                        authentication.getName()));
    }
}
