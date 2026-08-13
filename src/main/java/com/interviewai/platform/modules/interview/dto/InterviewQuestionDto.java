package com.interviewai.platform.modules.interview.dto;

import com.interviewai.platform.modules.question.entity.DifficultyLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewQuestionDto {

    private Long id;
    private Long questionId;
    private String title;
    private String problemDescription;
    private String expectedKeyPoints;
    private DifficultyLevel difficulty;
    private String categoryName;
    private Set<String> tags;
    private String userAnswer;
    private String aiFeedback;
    private Integer score;
    private String suggestedImprovements;
    private LocalDateTime answeredAt;
}
