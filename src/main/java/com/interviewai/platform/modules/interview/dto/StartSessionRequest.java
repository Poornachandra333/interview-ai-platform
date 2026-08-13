package com.interviewai.platform.modules.interview.dto;

import com.interviewai.platform.modules.question.entity.DifficultyLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartSessionRequest {

    private Long categoryId;
    
    private DifficultyLevel difficulty;

    @Min(value = 1, message = "Session must have at least 1 question")
    @Max(value = 20, message = "Session cannot exceed 20 questions")
    @Builder.Default
    private int numberOfQuestions = 5;
}
