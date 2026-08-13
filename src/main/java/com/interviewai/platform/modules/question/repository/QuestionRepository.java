package com.interviewai.platform.modules.question.repository;

import com.interviewai.platform.modules.question.entity.DifficultyLevel;
import com.interviewai.platform.modules.question.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {

    @Query(value = "SELECT * FROM questions q WHERE " +
            "(:categoryId IS NULL OR q.category_id = :categoryId) AND " +
            "(:difficulty IS NULL OR q.difficulty = :difficulty) " +
            "ORDER BY RAND() LIMIT :limitCount", nativeQuery = true)
    List<Question> findRandomQuestions(
            @Param("categoryId") Long categoryId,
            @Param("difficulty") String difficulty,
            @Param("limitCount") int limitCount);
}
