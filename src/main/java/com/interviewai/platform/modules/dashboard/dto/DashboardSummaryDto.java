package com.interviewai.platform.modules.dashboard.dto;

import com.interviewai.platform.modules.interview.dto.SessionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDto {

    private long totalSessions;
    private long completedSessions;
    private long inProgressSessions;
    private Double overallAverageScore;
    private List<TopicPerformanceDto> strongTopics;
    private List<TopicPerformanceDto> weakTopics;
    private List<TopicPerformanceDto> allTopicPerformances;
    private List<SessionResponse> recentSessions;
}
