
package com.learneo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.LearningRequestDTO;
import com.learneo.dto.LearningRequestResponse;
import com.learneo.entity.LearningRequest;
import com.learneo.service.LearningRequestService;

@RestController
@RequestMapping("/api/learning-requests")
public class LearningRequestController {

    private final LearningRequestService requestService;

    public LearningRequestController(LearningRequestService requestService) {
        this.requestService = requestService;
    }

    private LearningRequestResponse convertToResponse(LearningRequest request) {
        LearningRequestResponse response = new LearningRequestResponse();

        response.setId(request.getId());
        response.setLearnerId(request.getLearner().getId());
        response.setLearnerName(request.getLearner().getName());
        response.setTeacherId(request.getTeacher().getId());
        response.setTeacherName(request.getTeacher().getName());
        response.setSkillId(request.getSkill().getId());
        response.setSkillName(request.getSkill().getName());
        response.setMessage(request.getMessage());
        response.setStatus(request.getStatus());
        response.setCreatedAt(request.getCreatedAt());

        return response;
    }

    @PostMapping
    public ResponseEntity<LearningRequestResponse> createRequest(
            @RequestBody LearningRequestDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        LearningRequest request =
                requestService.createRequest(dto, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertToResponse(request));
    }

    @GetMapping("/learner/{learnerId}")
    public ResponseEntity<List<LearningRequestResponse>> getLearnerRequests(
            @PathVariable Long learnerId,
            @AuthenticationPrincipal UserDetails userDetails) {

        List<LearningRequestResponse> response =
                requestService.getLearnerRequests(
                        learnerId, userDetails.getUsername())
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<LearningRequestResponse>> getTeacherRequests(
            @PathVariable Long teacherId,
            @AuthenticationPrincipal UserDetails userDetails) {

        List<LearningRequestResponse> response =
                requestService.getTeacherRequests(
                        teacherId, userDetails.getUsername())
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningRequestResponse> getRequestById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        LearningRequest request =
                requestService.getRequestById(id, userDetails.getUsername());

        return ResponseEntity.ok(convertToResponse(request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<LearningRequestResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @AuthenticationPrincipal UserDetails userDetails) {

        LearningRequest request =
                requestService.updateStatus(
                        id, status, userDetails.getUsername());

        return ResponseEntity.ok(convertToResponse(request));
    }
}
