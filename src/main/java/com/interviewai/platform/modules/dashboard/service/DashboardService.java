package com.interviewai.platform.modules.dashboard.service;

import com.interviewai.platform.modules.dashboard.dto.DashboardSummaryDto;
import com.interviewai.platform.modules.dashboard.dto.TopicPerformanceDto;
import com.interviewai.platform.modules.interview.dto.SessionResponse;
import com.interviewai.platform.modules.interview.entity.InterviewQuestion;
import com.interviewai.platform.modules.interview.entity.InterviewSession;
import com.interviewai.platform.modules.interview.entity.SessionStatus;
import com.interviewai.platform.modules.interview.repository.InterviewQuestionRepository;
import com.interviewai.platform.modules.interview.repository.InterviewSessionRepository;
import com.interviewai.platform.modules.interview.service.InterviewSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final InterviewSessionRepository sessionRepository;
    private final InterviewQuestionRepository interviewQuestionRepository;
    private final InterviewSessionService interviewSessionService;

    @Transactional(readOnly = true)
    public DashboardSummaryDto getCandidateDashboardSummary(Long userId) {
        log.info("Computing candidate dashboard summary for user ID: {}", userId);

        long totalSessions = sessionRepository.countByUserIdAndStatus(userId, SessionStatus.IN_PROGRESS)
                + sessionRepository.countByUserIdAndStatus(userId, SessionStatus.COMPLETED)
                + sessionRepository.countByUserIdAndStatus(userId, SessionStatus.CANCELLED);

        long completedSessions = sessionRepository.countByUserIdAndStatus(userId, SessionStatus.COMPLETED);
        long inProgressSessions = sessionRepository.countByUserIdAndStatus(userId, SessionStatus.IN_PROGRESS);

        Double avgScore = sessionRepository.findAverageScoreByUserId(userId);
        if (avgScore != null) {
            avgScore = Math.round(avgScore * 10.0) / 10.0;
        }

        List<TopicPerformanceDto> allTopics = getTopicPerformances(userId);

        List<TopicPerformanceDto> strongTopics = allTopics.stream()
                .filter(t -> "STRONG".equalsIgnoreCase(t.getPerformanceLevel()))
                .toList();

        List<TopicPerformanceDto> weakTopics = allTopics.stream()
                .filter(t -> "WEAK".equalsIgnoreCase(t.getPerformanceLevel()))
                .toList();

        List<SessionResponse> recentSessions = sessionRepository.findByUserIdOrderByStartedAtDesc(userId, PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(interviewSessionService::mapToSessionResponse)
                .toList();

        return DashboardSummaryDto.builder()
                .totalSessions(totalSessions)
                .completedSessions(completedSessions)
                .inProgressSessions(inProgressSessions)
                .overallAverageScore(avgScore)
                .strongTopics(strongTopics)
                .weakTopics(weakTopics)
                .allTopicPerformances(allTopics)
                .recentSessions(recentSessions)
                .build();
    }

    @Transactional(readOnly = true)
    public List<TopicPerformanceDto> getTopicPerformances(Long userId) {
        List<InterviewQuestion> scoredQuestions = interviewQuestionRepository.findAllScoredQuestionsByUserId(userId);

        Map<String, List<Integer>> categoryScores = new HashMap<>();

        for (InterviewQuestion iq : scoredQuestions) {
            if (iq.getQuestion() != null && iq.getQuestion().getCategory() != null && iq.getScore() != null) {
                String categoryName = iq.getQuestion().getCategory().getName();
                categoryScores.computeIfAbsent(categoryName, k -> new ArrayList<>()).add(iq.getScore());
            }
        }

        List<TopicPerformanceDto> list = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : categoryScores.entrySet()) {
            String category = entry.getKey();
            List<Integer> scores = entry.getValue();
            double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            double roundedAvg = Math.round(avg * 10.0) / 10.0;

            String level;
            if (roundedAvg >= 75.0) {
                level = "STRONG";
            } else if (roundedAvg <= 60.0) {
                level = "WEAK";
            } else {
                level = "MODERATE";
            }

            list.add(TopicPerformanceDto.builder()
                    .categoryName(category)
                    .totalQuestionsAttempted(scores.size())
                    .averageScore(roundedAvg)
                    .performanceLevel(level)
                    .build());
        }

        list.sort(Comparator.comparing(TopicPerformanceDto::getAverageScore).reversed());
        return list;
    }
}
