package com.interviewai.platform.modules.interview.service;

import com.interviewai.platform.common.api.PageResponse;
import com.interviewai.platform.common.exception.BadRequestException;
import com.interviewai.platform.common.exception.ResourceNotFoundException;
import com.interviewai.platform.modules.ai.dto.AiEvaluationResult;
import com.interviewai.platform.modules.ai.dto.GeneratedQuestionDto;
import com.interviewai.platform.modules.ai.dto.HintResponse;
import com.interviewai.platform.modules.ai.service.AiEvaluationService;
import com.interviewai.platform.modules.interview.dto.*;
import com.interviewai.platform.modules.interview.entity.InterviewQuestion;
import com.interviewai.platform.modules.interview.entity.InterviewSession;
import com.interviewai.platform.modules.interview.entity.SessionStatus;
import com.interviewai.platform.modules.interview.repository.InterviewQuestionRepository;
import com.interviewai.platform.modules.interview.repository.InterviewSessionRepository;
import com.interviewai.platform.modules.question.entity.Question;
import com.interviewai.platform.modules.question.entity.Tag;
import com.interviewai.platform.modules.question.repository.QuestionRepository;
import com.interviewai.platform.modules.user.entity.User;
import com.interviewai.platform.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewSessionService {

    private final InterviewSessionRepository sessionRepository;
    private final InterviewQuestionRepository interviewQuestionRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final AiEvaluationService aiEvaluationService;

    @Transactional
    public SessionDetailResponse startSession(Long userId, StartSessionRequest request) {
        log.info("User ID {} starting new interview session", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String diffStr = request.getDifficulty() != null ? request.getDifficulty().name() : null;
        List<Question> randomQuestions = questionRepository.findRandomQuestions(
                request.getCategoryId(),
                diffStr,
                request.getNumberOfQuestions()
        );

        if (randomQuestions.isEmpty()) {
            throw new BadRequestException("No questions available matching the specified category and difficulty criteria.");
        }

        InterviewSession session = InterviewSession.builder()
                .user(user)
                .status(SessionStatus.IN_PROGRESS)
                .totalQuestions(randomQuestions.size())
                .answeredQuestions(0)
                .build();

        for (Question q : randomQuestions) {
            InterviewQuestion iq = InterviewQuestion.builder()
                    .question(q)
                    .build();
            session.addInterviewQuestion(iq);
        }

        InterviewSession savedSession = sessionRepository.save(session);
        log.info("Started session ID {} with {} questions", savedSession.getId(), randomQuestions.size());

        return mapToDetailResponse(savedSession);
    }

    @Transactional
    public InterviewQuestionDto submitAnswer(Long userId, Long sessionId, SubmitAnswerRequest request) {
        log.info("User ID {} submitting answer for session ID {}, question ID {}", userId, sessionId, request.getQuestionId());

        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview Session not found for this user"));

        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new BadRequestException("Cannot submit answers to a completed or cancelled session");
        }

        InterviewQuestion interviewQuestion = interviewQuestionRepository.findBySessionIdAndQuestionId(sessionId, request.getQuestionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found in this interview session"));

        boolean isFirstAnswer = interviewQuestion.getUserAnswer() == null;

        interviewQuestion.setUserAnswer(request.getUserAnswer());
        interviewQuestion.setAnsweredAt(LocalDateTime.now());

        if (isFirstAnswer) {
            session.setAnsweredQuestions(session.getAnsweredQuestions() + 1);
        }

        // Trigger Spring AI evaluation
        Question q = interviewQuestion.getQuestion();
        AiEvaluationResult eval = aiEvaluationService.evaluateCandidateAnswer(
                q.getTitle(),
                q.getProblemDescription(),
                q.getExpectedKeyPoints(),
                request.getUserAnswer()
        );

        interviewQuestion.setScore(eval.getScore());
        interviewQuestion.setAiFeedback(eval.getFeedback());
        if (eval.getImprovements() != null && !eval.getImprovements().isEmpty()) {
            interviewQuestion.setSuggestedImprovements(String.join("; ", eval.getImprovements()));
        }

        interviewQuestionRepository.save(interviewQuestion);
        sessionRepository.save(session);

        return mapToInterviewQuestionDto(interviewQuestion);
    }

    @Transactional
    public SessionDetailResponse completeSession(Long userId, Long sessionId) {
        log.info("User ID {} completing session ID {}", userId, sessionId);

        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview Session not found for this user"));

        if (session.getStatus() == SessionStatus.COMPLETED) {
            return mapToDetailResponse(session);
        }

        List<InterviewQuestion> questions = session.getInterviewQuestions();
        List<Integer> scores = questions.stream()
                .map(InterviewQuestion::getScore)
                .filter(Objects::nonNull)
                .toList();

        if (!scores.isEmpty()) {
            double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            session.setOverallScore(Math.round(avg * 10.0) / 10.0);
        }

        session.setStatus(SessionStatus.COMPLETED);
        session.setCompletedAt(LocalDateTime.now());

        InterviewSession completed = sessionRepository.save(session);
        return mapToDetailResponse(completed);
    }

    @Transactional(readOnly = true)
    public HintResponse getQuestionHint(Long userId, Long sessionId, Long questionId) {
        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview Session not found for this user"));

        InterviewQuestion iq = interviewQuestionRepository.findBySessionIdAndQuestionId(session.getId(), questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found in this interview session"));

        Question q = iq.getQuestion();
        return aiEvaluationService.generateHint(q.getId(), q.getTitle(), q.getProblemDescription(), iq.getUserAnswer());
    }

    @Transactional(readOnly = true)
    public GeneratedQuestionDto generateSimilarQuestion(Long questionId) {
        Question q = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", questionId));

        String categoryName = q.getCategory() != null ? q.getCategory().getName() : null;
        String difficulty = q.getDifficulty() != null ? q.getDifficulty().name() : "MEDIUM";

        return aiEvaluationService.generateSimilarQuestion(q.getTitle(), q.getProblemDescription(), categoryName, difficulty);
    }

    @Transactional(readOnly = true)
    public PageResponse<SessionResponse> getUserSessions(Long userId, Pageable pageable) {
        Page<InterviewSession> page = sessionRepository.findByUserIdOrderByStartedAtDesc(userId, pageable);
        List<SessionResponse> dtos = page.getContent().stream()
                .map(this::mapToSessionResponse)
                .toList();

        return PageResponse.from(page, dtos);
    }

    @Transactional(readOnly = true)
    public SessionDetailResponse getSessionDetails(Long userId, Long sessionId) {
        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview Session not found for this user"));
        return mapToDetailResponse(session);
    }

    public SessionResponse mapToSessionResponse(InterviewSession session) {
        return SessionResponse.builder()
                .id(session.getId())
                .status(session.getStatus())
                .totalQuestions(session.getTotalQuestions())
                .answeredQuestions(session.getAnsweredQuestions())
                .overallScore(session.getOverallScore())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .build();
    }

    public SessionDetailResponse mapToDetailResponse(InterviewSession session) {
        List<InterviewQuestionDto> questionDtos = session.getInterviewQuestions().stream()
                .map(this::mapToInterviewQuestionDto)
                .toList();

        return SessionDetailResponse.builder()
                .id(session.getId())
                .status(session.getStatus())
                .totalQuestions(session.getTotalQuestions())
                .answeredQuestions(session.getAnsweredQuestions())
                .overallScore(session.getOverallScore())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .questions(questionDtos)
                .build();
    }

    public InterviewQuestionDto mapToInterviewQuestionDto(InterviewQuestion iq) {
        Question q = iq.getQuestion();
        Set<String> tagNames = q.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        return InterviewQuestionDto.builder()
                .id(iq.getId())
                .questionId(q.getId())
                .title(q.getTitle())
                .problemDescription(q.getProblemDescription())
                .expectedKeyPoints(q.getExpectedKeyPoints())
                .difficulty(q.getDifficulty())
                .categoryName(q.getCategory() != null ? q.getCategory().getName() : null)
                .tags(tagNames)
                .userAnswer(iq.getUserAnswer())
                .aiFeedback(iq.getAiFeedback())
                .score(iq.getScore())
                .suggestedImprovements(iq.getSuggestedImprovements())
                .answeredAt(iq.getAnsweredAt())
                .build();
    }
}
