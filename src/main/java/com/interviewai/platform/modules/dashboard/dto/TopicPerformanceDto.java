package com.interviewai.platform.modules.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicPerformanceDto {

    private String categoryName;
    private int totalQuestionsAttempted;
    private Double averageScore;
    private String performanceLevel; // "STRONG", "MODERATE", "WEAK"
}
