package com.interviewai.platform.modules.interview.repository;

import com.interviewai.platform.modules.interview.entity.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    Optional<InterviewQuestion> findBySessionIdAndQuestionId(Long sessionId, Long questionId);

    List<InterviewQuestion> findBySessionId(Long sessionId);

    @Query("SELECT iq FROM InterviewQuestion iq WHERE iq.session.user.id = :userId AND iq.score IS NOT NULL")
    List<InterviewQuestion> findAllScoredQuestionsByUserId(@Param("userId") Long userId);
}
