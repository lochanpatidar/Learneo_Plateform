
package com.learneo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learneo.dto.LearningRequestDTO;
import com.learneo.entity.LearningRequest;
import com.learneo.entity.User;
import com.learneo.entity.Skill;
import com.learneo.repository.LearningRequestRepository;
import com.learneo.repository.UserRepository;
import com.learneo.repository.SkillRepository;
import com.learneo.repository.UserSkillRepository;

@Service
public class LearningRequestService {

    private final LearningRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;

    public LearningRequestService(
            LearningRequestRepository requestRepository,
            UserRepository userRepository,
            SkillRepository skillRepository,
            UserSkillRepository userSkillRepository) {

        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
    }

    // Create learning request
    public LearningRequest createRequest(LearningRequestDTO dto) {

        User learner = userRepository.findById(dto.getLearnerId())
                .orElseThrow(() -> new RuntimeException("Learner not found"));

        User teacher = userRepository.findById(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Skill skill = skillRepository.findById(dto.getSkillId())
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        if (learner.getId().equals(teacher.getId())) {
            throw new RuntimeException("You cannot send request to yourself");
        }

        boolean isTeacher = userSkillRepository
                .existsByUserIdAndSkillIdAndSkillType(
                        teacher.getId(), skill.getId(), "TEACH");

        if (!isTeacher) {
            throw new RuntimeException(
                    "This user is not registered as a teacher for this skill");
        }

        LearningRequest request = new LearningRequest();

        request.setLearner(learner);
        request.setTeacher(teacher);
        request.setSkill(skill);
        request.setMessage(dto.getMessage());
        request.setStatus("PENDING");

        return requestRepository.save(request);
    }

    // Get requests sent by learner
    public List<LearningRequest> getLearnerRequests(Long learnerId) {

        if (!userRepository.existsById(learnerId)) {
            throw new RuntimeException("Learner not found");
        }

        return requestRepository.findByLearnerId(learnerId);
    }

    // Get requests received by teacher
    public List<LearningRequest> getTeacherRequests(Long teacherId) {

        if (!userRepository.existsById(teacherId)) {
            throw new RuntimeException("Teacher not found");
        }

        return requestRepository.findByTeacherId(teacherId);
    }

    // Get request by ID
    public LearningRequest getRequestById(Long id) {

        return requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    // Accept or reject request
    public LearningRequest updateStatus(Long id, String status) {

        LearningRequest request = getRequestById(id);

        if (!status.equals("ACCEPTED") && !status.equals("REJECTED")) {
            throw new RuntimeException(
                    "Status must be ACCEPTED or REJECTED");
        }

        if (!request.getStatus().equals("PENDING")) {
            throw new RuntimeException(
                    "Only pending requests can be updated");
        }

        request.setStatus(status);

        return requestRepository.save(request);
    }
}
