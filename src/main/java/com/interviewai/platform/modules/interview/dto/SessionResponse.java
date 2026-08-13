package com.interviewai.platform.modules.interview.dto;

import com.interviewai.platform.modules.interview.entity.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponse {

    private Long id;
    private SessionStatus status;
    private int totalQuestions;
    private int answeredQuestions;
    private Double overallScore;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
