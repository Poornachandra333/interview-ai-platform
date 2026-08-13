package com.interviewai.platform.modules.question.dto;

import com.interviewai.platform.modules.question.entity.DifficultyLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionRequest {

    @NotBlank(message = "Question title is required")
    private String title;

    @NotBlank(message = "Problem description is required")
    private String problemDescription;

    private String expectedKeyPoints;

    @NotNull(message = "Difficulty level is required")
    private DifficultyLevel difficulty;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private Set<String> tags;
}
