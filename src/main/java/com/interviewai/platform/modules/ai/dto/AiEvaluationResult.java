package com.interviewai.platform.modules.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiEvaluationResult {

    private Integer score;
    private String feedback;
    private List<String> strengths;
    private List<String> improvements;
    private String sampleAnswer;
}
