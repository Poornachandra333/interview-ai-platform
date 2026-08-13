package com.interviewai.platform.modules.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneratedQuestionDto {

    private String title;
    private String problemDescription;
    private String expectedKeyPoints;
    private String difficulty;
}
