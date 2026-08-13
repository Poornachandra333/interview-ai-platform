package com.interviewai.platform.modules.question.dto;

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
public class QuestionResponse {

    private Long id;
    private String title;
    private String problemDescription;
    private String expectedKeyPoints;
    private DifficultyLevel difficulty;
    private CategoryDto category;
    private Set<TagDto> tags;
    private LocalDateTime createdAt;
}
