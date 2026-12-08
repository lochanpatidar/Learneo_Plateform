
package com.learneo.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.learneo.dto.LearningResourceResponse;
import com.learneo.entity.LearningResource;
import com.learneo.service.LearningResourceService;

@RestController
@RequestMapping("/api/resources")
public class LearningResourceController {

    private final LearningResourceService resourceService;

    public LearningResourceController(
            LearningResourceService resourceService) {

        this.resourceService = resourceService;
    }

    // Upload resource
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<LearningResourceResponse> uploadResource(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(value = "sessionId", required = false)
            Long sessionId,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false)
            String description,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                resourceService.uploadResource(
                        userDetails.getUsername(),
                        sessionId,
                        title,
                        description,
                        file
                )
        );
    }

    // Get logged-in user's resources
    @GetMapping("/my")
    public ResponseEntity<List<LearningResourceResponse>> getUserResources(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                resourceService.getUserResources(
                        userDetails.getUsername())
        );
    }

    // Get resources related to a session
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<LearningResourceResponse>> getSessionResources(
            @PathVariable Long sessionId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                resourceService.getSessionResources(
                        sessionId, userDetails.getUsername())
        );
    }

    // Download resource
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadResource(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        LearningResource resource =
                resourceService.getResourceById(
                        id, userDetails.getUsername());

        Resource file = resourceService.loadFileAsResource(
                resource.getFilePath());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + resource.getFileName().replace("\"", "")
                                + "\""
                )
                .body(file);
    }

    // Delete own uploaded resource
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteResource(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        resourceService.deleteResource(
                id, userDetails.getUsername());

        return ResponseEntity.ok(
                "Resource deleted successfully");
    }
}
