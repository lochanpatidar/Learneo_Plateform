
package com.learneo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.LearningRequestDTO;
import com.learneo.dto.LearningRequestResponse;
import com.learneo.entity.LearningRequest;
import com.learneo.service.LearningRequestService;

@RestController
@RequestMapping("/api/learning-requests")
public class LearningRequestController {

    private final LearningRequestService requestService;

    public LearningRequestController(
            LearningRequestService requestService) {
        this.requestService = requestService;
    }

    // Convert entity into safe response DTO
    private LearningRequestResponse convertToResponse(
            LearningRequest request) {

        LearningRequestResponse response =
                new LearningRequestResponse();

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

    // Create request
    @PostMapping
    public ResponseEntity<?> createRequest(
            @RequestBody LearningRequestDTO dto) {

        try {
            LearningRequest request =
                    requestService.createRequest(dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToResponse(request));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get learner requests
    @GetMapping("/learner/{learnerId}")
    public ResponseEntity<?> getLearnerRequests(
            @PathVariable("learnerId") Long learnerId) {

        try {
            List<LearningRequestResponse> response =
                    requestService.getLearnerRequests(learnerId)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get teacher requests
    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<?> getTeacherRequests(
            @PathVariable("teacherId") Long teacherId) {

        try {
            List<LearningRequestResponse> response =
                    requestService.getTeacherRequests(teacherId)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get request by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getRequestById(
            @PathVariable("id") Long id) {

        try {
            LearningRequest request =
                    requestService.getRequestById(id);

            return ResponseEntity.ok(convertToResponse(request));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Accept or reject request
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") String status) {

        try {
            LearningRequest request =
                    requestService.updateStatus(id, status.toUpperCase());

            return ResponseEntity.ok(convertToResponse(request));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
