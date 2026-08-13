package com.interviewai.platform.modules.interview.repository;

import com.interviewai.platform.modules.interview.entity.InterviewSession;
import com.interviewai.platform.modules.interview.entity.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    Page<InterviewSession> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);

    Optional<InterviewSession> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT COUNT(s) FROM InterviewSession s WHERE s.user.id = :userId AND s.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") SessionStatus status);

    @Query("SELECT AVG(s.overallScore) FROM InterviewSession s WHERE s.user.id = :userId AND s.status = 'COMPLETED' AND s.overallScore IS NOT NULL")
    Double findAverageScoreByUserId(@Param("userId") Long userId);

    List<InterviewSession> findByUserIdAndStatus(Long userId, SessionStatus status);
}
