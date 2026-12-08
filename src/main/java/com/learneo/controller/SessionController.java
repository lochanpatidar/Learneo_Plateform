
package com.learneo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.SessionDTO;
import com.learneo.dto.SessionResponse;
import com.learneo.service.SessionService;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    public SessionResponse createSession(
            @RequestBody SessionDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        return sessionService.createSession(
                dto, userDetails.getUsername());
    }

    @GetMapping("/{id}")
    public SessionResponse getSessionById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return sessionService.getSessionById(
                id, userDetails.getUsername());
    }

    @GetMapping("/user/{userId}")
    public List<SessionResponse> getUserSessions(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return sessionService.getUserSessions(
                userId, userDetails.getUsername());
    }

    @GetMapping("/request/{requestId}")
    public List<SessionResponse> getRequestSessions(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return sessionService.getRequestSessions(
                requestId, userDetails.getUsername());
    }

    @PutMapping("/{id}/status")
    public SessionResponse updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @AuthenticationPrincipal UserDetails userDetails) {

        return sessionService.updateStatus(
                id, userDetails.getUsername(), status);
    }
}
