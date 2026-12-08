
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.Session;

public interface SessionRepository extends JpaRepository<Session, Long> {

    // Learner ya teacher ke saare sessions
    List<Session> findByLearnerIdOrTeacherIdOrderByStartTimeAsc(
            Long learnerId, Long teacherId);

    // Kisi particular learning request ke sessions
    List<Session> findByLearningRequestIdOrderByStartTimeAsc(
            Long requestId);

    // Teacher ke confirmed sessions
    List<Session> findByTeacherIdAndStatus(
            Long teacherId, String status);
}
