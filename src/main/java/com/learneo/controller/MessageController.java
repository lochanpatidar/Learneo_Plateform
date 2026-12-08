
package com.learneo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.MessageDTO;
import com.learneo.dto.MessageResponse;
import com.learneo.service.MessageService;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // Send message
    @PostMapping("/send")
    public ResponseEntity<MessageResponse> sendMessage(
            @RequestBody MessageDTO dto,
            Authentication authentication) {

        return ResponseEntity.ok(
                messageService.sendMessage(
                        dto, authentication.getName()));
    }

    // Get conversation with another user
    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<List<MessageResponse>> getConversation(
            @PathVariable Long otherUserId,
            Authentication authentication) {

        return ResponseEntity.ok(
                messageService.getConversation(
                        otherUserId, authentication.getName()));
    }

    // Get my unread messages
    @GetMapping("/unread")
    public ResponseEntity<List<MessageResponse>> getUnreadMessages(
            Authentication authentication) {

        return ResponseEntity.ok(
                messageService.getUnreadMessages(
                        authentication.getName()));
    }

    // Get my unread count
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication) {

        return ResponseEntity.ok(
                messageService.getUnreadCount(
                        authentication.getName()));
    }

    // Mark messages received from a user as read
    @PutMapping("/read/{senderId}")
    public ResponseEntity<String> markMessagesAsRead(
            @PathVariable Long senderId,
            Authentication authentication) {

        return ResponseEntity.ok(
                messageService.markMessagesAsRead(
                        senderId, authentication.getName()));
    }
}
