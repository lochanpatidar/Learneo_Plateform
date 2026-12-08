
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.LearningRequest;

public interface LearningRequestRepository
        extends JpaRepository<LearningRequest, Long> {

    List<LearningRequest> findByLearnerId(Long learnerId);

    List<LearningRequest> findByTeacherId(Long teacherId);

    boolean existsByLearnerIdAndTeacherIdAndSkillIdAndStatus(
            Long learnerId,
            Long teacherId,
            Long skillId,
            String status
    );
}
