
package com.learneo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.MessageDTO;
import com.learneo.dto.MessageResponse;
import com.learneo.entity.Message;
import com.learneo.entity.User;
import com.learneo.repository.MessageRepository;
import com.learneo.repository.UserBlockRepository;
import com.learneo.repository.UserRepository;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final UserBlockRepository blockRepository;

    public MessageService(
            MessageRepository messageRepository,
            UserRepository userRepository,
            UserBlockRepository blockRepository) {

        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.blockRepository = blockRepository;
    }

    // Get authenticated user
    private User getAuthenticatedUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Check whether messaging is blocked
    private boolean isBlocked(Long userId1, Long userId2) {

        boolean blockedByFirst =
                blockRepository.existsByBlockerIdAndBlockedUserId(
                        userId1, userId2);

        boolean blockedBySecond =
                blockRepository.existsByBlockerIdAndBlockedUserId(
                        userId2, userId1);

        return blockedByFirst || blockedBySecond;
    }

    // Send message
    public MessageResponse sendMessage(
            MessageDTO dto,
            String authenticatedEmail) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Message details are required");
        }

        User sender = getAuthenticatedUser(authenticatedEmail);

        if (dto.getReceiverId() == null) {
            throw new IllegalArgumentException(
                    "Receiver ID is required");
        }

        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() ->
                        new RuntimeException("Receiver not found"));

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException(
                    "You cannot message yourself");
        }

        if (dto.getContent() == null || dto.getContent().isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty");
        }

        if (dto.getContent().length() > 3000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 3000 characters");
        }

        if (isBlocked(sender.getId(), receiver.getId())) {
            throw new IllegalArgumentException(
                    "Messaging is not allowed between these users");
        }

        Message message = new Message();

        // Sender is always the authenticated user
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(dto.getContent().trim());
        message.setIsRead(false);

        return convertToResponse(messageRepository.save(message));
    }

    // Get conversation between authenticated user and another user
    public List<MessageResponse> getConversation(
            Long otherUserId,
            String authenticatedEmail) {

        if (otherUserId == null) {
            throw new IllegalArgumentException(
                    "User ID is required");
        }

        User currentUser = getAuthenticatedUser(authenticatedEmail);

        if (currentUser.getId().equals(otherUserId)) {
            throw new IllegalArgumentException(
                    "You cannot open a conversation with yourself");
        }

        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (isBlocked(currentUser.getId(), otherUser.getId())) {
            throw new IllegalArgumentException(
                    "Conversation is blocked");
        }

        return messageRepository
                .findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByCreatedAtAsc(
                        currentUser.getId(),
                        otherUser.getId(),
                        currentUser.getId(),
                        otherUser.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get unread messages of authenticated user
    public List<MessageResponse> getUnreadMessages(
            String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        return messageRepository
                .findByReceiverIdAndIsReadFalse(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get unread count of authenticated user
    public long getUnreadCount(String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        return messageRepository
                .countByReceiverIdAndIsReadFalse(user.getId());
    }

    // Mark received messages from a particular sender as read
    @Transactional
    public String markMessagesAsRead(
            Long senderId,
            String authenticatedEmail) {

        if (senderId == null) {
            throw new IllegalArgumentException(
                    "Sender ID is required");
        }

        User receiver = getAuthenticatedUser(authenticatedEmail);

        if (receiver.getId().equals(senderId)) {
            throw new IllegalArgumentException(
                    "Invalid sender ID");
        }

        if (!userRepository.existsById(senderId)) {
            throw new RuntimeException("Sender not found");
        }

        List<Message> messages =
                messageRepository.findBySenderIdAndReceiverIdAndIsReadFalse(
                        senderId, receiver.getId());

        for (Message message : messages) {
            message.setIsRead(true);
        }

        messageRepository.saveAll(messages);

        return "Messages marked as read";
    }

    // Convert entity to response
    private MessageResponse convertToResponse(Message message) {

        MessageResponse response = new MessageResponse();

        response.setId(message.getId());

        response.setSenderId(message.getSender().getId());
        response.setSenderName(message.getSender().getName());

        response.setReceiverId(message.getReceiver().getId());
        response.setReceiverName(message.getReceiver().getName());

        response.setContent(message.getContent());
        response.setIsRead(message.getIsRead());
        response.setCreatedAt(message.getCreatedAt());

        return response;
    }
}
