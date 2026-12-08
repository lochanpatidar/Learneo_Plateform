
package com.learneo.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.learneo.dto.LearningResourceResponse;
import com.learneo.entity.LearningResource;
import com.learneo.entity.Session;
import com.learneo.entity.User;
import com.learneo.repository.LearningResourceRepository;
import com.learneo.repository.SessionRepository;
import com.learneo.repository.UserRepository;

@Service
public class LearningResourceService {

    private final LearningResourceRepository resourceRepository;
    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;

    private final Path storageLocation = Paths.get(
            "uploads", "learning-resources"
    ).toAbsolutePath().normalize();

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "png", "jpg", "jpeg", "doc", "docx", "txt");

    public LearningResourceService(
            LearningResourceRepository resourceRepository,
            UserRepository userRepository,
            SessionRepository sessionRepository) {

        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    // Find authenticated user using JWT email
    private User getAuthenticatedUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Check whether user is a participant of the session
    private boolean isSessionParticipant(Session session, Long userId) {

        return session.getLearner().getId().equals(userId)
                || session.getTeacher().getId().equals(userId);
    }

    // Check whether user can access a resource
    private boolean canAccessResource(
            LearningResource resource, Long userId) {

        if (resource.getUser().getId().equals(userId)) {
            return true;
        }

        Session session = resource.getSession();

        return session != null
                && isSessionParticipant(session, userId);
    }

    // Upload resource
    @Transactional
    public LearningResourceResponse uploadResource(
            String authenticatedEmail,
            Long sessionId,
            String title,
            String description,
            MultipartFile file) {

        User user = getAuthenticatedUser(authenticatedEmail);

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a file");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size must be below 10 MB");
        }

        String originalFileName = StringUtils.getFilename(
                StringUtils.cleanPath(
                        file.getOriginalFilename() == null
                                ? "resource"
                                : file.getOriginalFilename()
                )
        );

        if (originalFileName == null || originalFileName.isBlank()
                || originalFileName.contains("\r")
                || originalFileName.contains("\n")) {

            throw new IllegalArgumentException(
                    "Invalid file name");
        }

        String extension =
                StringUtils.getFilenameExtension(originalFileName);

        if (extension == null
                || !ALLOWED_EXTENSIONS.contains(
                        extension.toLowerCase(Locale.ROOT))) {

            throw new IllegalArgumentException(
                    "File type not allowed");
        }

        Session session = null;

        if (sessionId != null) {

            session = sessionRepository.findById(sessionId)
                    .orElseThrow(() ->
                            new RuntimeException("Session not found"));

            if (!isSessionParticipant(session, user.getId())) {
                throw new AccessDeniedException(
                        "You are not part of this session");
            }
        }

        String safeExtension = extension.toLowerCase(Locale.ROOT);

        try {
            Files.createDirectories(storageLocation);

            String storedFileName =
                    UUID.randomUUID() + "." + safeExtension;

            Path targetPath = storageLocation
                    .resolve(storedFileName)
                    .normalize();

            if (!targetPath.startsWith(storageLocation)) {
                throw new IllegalArgumentException(
                        "Invalid file path");
            }

            file.transferTo(targetPath.toFile());

            try {
                LearningResource resource = new LearningResource();

                resource.setUser(user);
                resource.setSession(session);
                resource.setTitle(title.trim());
                resource.setDescription(description);
                resource.setFileName(originalFileName);
                resource.setFilePath(storedFileName);
                resource.setFileType(safeExtension);

                LearningResource saved =
                        resourceRepository.save(resource);

                return convertToResponse(saved);

            } catch (RuntimeException e) {
                Files.deleteIfExists(targetPath);
                throw e;
            }

        } catch (IOException e) {
            throw new RuntimeException("File upload failed");
        }
    }

    // Get authenticated user's uploaded resources
    @Transactional(readOnly = true)
    public List<LearningResourceResponse> getUserResources(
            String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        return resourceRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get resources related to a session
    @Transactional(readOnly = true)
    public List<LearningResourceResponse> getSessionResources(
            Long sessionId, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new RuntimeException("Session not found"));

        if (!isSessionParticipant(session, user.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to access this session's resources");
        }

        return resourceRepository
                .findBySessionIdOrderByCreatedAtDesc(sessionId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Find resource only if authenticated user has access
    @Transactional(readOnly = true)
    public LearningResource getResourceById(
            Long id, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        LearningResource resource = resourceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Resource not found"));

        if (!canAccessResource(resource, user.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to access this resource");
        }

        return resource;
    }

    // Load file for download
    public Resource loadFileAsResource(String filePath) {

        try {
            if (filePath == null || filePath.isBlank()) {
                throw new IllegalArgumentException(
                        "Invalid file path");
            }

            Path file = storageLocation
                    .resolve(filePath)
                    .normalize();

            if (!file.startsWith(storageLocation)) {
                throw new IllegalArgumentException(
                        "Invalid file path");
            }

            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }

            throw new RuntimeException("File not found");

        } catch (IOException e) {
            throw new RuntimeException("Could not load file");
        }
    }

    // Delete only own uploaded resource
    @Transactional
    public void deleteResource(
            Long resourceId, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        LearningResource resource = resourceRepository
                .findById(resourceId)
                .orElseThrow(() ->
                        new RuntimeException("Resource not found"));

        if (!resource.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You can delete only your own resource");
        }

        try {
            Path file = storageLocation
                    .resolve(resource.getFilePath())
                    .normalize();

            if (!file.startsWith(storageLocation)) {
                throw new IllegalArgumentException(
                        "Invalid file path");
            }

            Files.deleteIfExists(file);
            resourceRepository.delete(resource);

        } catch (IOException e) {
            throw new RuntimeException("Could not delete file");
        }
    }

    // Convert entity to response
    private LearningResourceResponse convertToResponse(
            LearningResource resource) {

        LearningResourceResponse response =
                new LearningResourceResponse();

        response.setId(resource.getId());
        response.setUserId(resource.getUser().getId());
        response.setUserName(resource.getUser().getName());

        if (resource.getSession() != null) {
            response.setSessionId(resource.getSession().getId());
        }

        response.setTitle(resource.getTitle());
        response.setDescription(resource.getDescription());
        response.setFileName(resource.getFileName());
        response.setFileType(resource.getFileType());
        response.setCreatedAt(resource.getCreatedAt());

        return response;
    }
}
