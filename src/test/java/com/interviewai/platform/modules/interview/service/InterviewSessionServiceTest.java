package com.interviewai.platform.modules.interview.service;

import com.interviewai.platform.common.exception.BadRequestException;
import com.interviewai.platform.common.exception.ResourceNotFoundException;
import com.interviewai.platform.modules.ai.dto.AiEvaluationResult;
import com.interviewai.platform.modules.ai.service.AiEvaluationService;
import com.interviewai.platform.modules.interview.dto.InterviewQuestionDto;
import com.interviewai.platform.modules.interview.dto.SessionDetailResponse;
import com.interviewai.platform.modules.interview.dto.StartSessionRequest;
import com.interviewai.platform.modules.interview.dto.SubmitAnswerRequest;
import com.interviewai.platform.modules.interview.entity.InterviewQuestion;
import com.interviewai.platform.modules.interview.entity.InterviewSession;
import com.interviewai.platform.modules.interview.entity.SessionStatus;
import com.interviewai.platform.modules.interview.repository.InterviewQuestionRepository;
import com.interviewai.platform.modules.interview.repository.InterviewSessionRepository;
import com.interviewai.platform.modules.question.entity.DifficultyLevel;
import com.interviewai.platform.modules.question.entity.Question;
import com.interviewai.platform.modules.question.repository.QuestionRepository;
import com.interviewai.platform.modules.user.entity.User;
import com.interviewai.platform.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterviewSessionServiceTest {

    @Mock
    private InterviewSessionRepository sessionRepository;

    @Mock
    private InterviewQuestionRepository interviewQuestionRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AiEvaluationService aiEvaluationService;

    @InjectMocks
    private InterviewSessionService sessionService;

    private User sampleUser;
    private Question sampleQuestion;
    private InterviewSession sampleSession;
    private InterviewQuestion sampleInterviewQuestion;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .email("user@example.com")
                .fullName("Test Candidate")
                .build();

        sampleQuestion = Question.builder()
                .id(101L)
                .title("Explain HashMap Internal Architecture")
                .problemDescription("How does HashMap handle bucket collisions in Java 8?")
                .expectedKeyPoints("Buckets, LinkedList conversion to Red-Black Tree at threshold 8, hash function")
                .difficulty(DifficultyLevel.MEDIUM)
                .tags(new HashSet<>())
                .build();

        sampleInterviewQuestion = InterviewQuestion.builder()
                .id(50L)
                .question(sampleQuestion)
                .build();

        sampleSession = InterviewSession.builder()
                .id(100L)
                .user(sampleUser)
                .status(SessionStatus.IN_PROGRESS)
                .totalQuestions(1)
                .answeredQuestions(0)
                .interviewQuestions(new ArrayList<>(List.of(sampleInterviewQuestion)))
                .build();
        sampleInterviewQuestion.setSession(sampleSession);
    }

    @Test
    @DisplayName("Should start new interview session successfully")
    void startSession_Success() {
        StartSessionRequest request = StartSessionRequest.builder()
                .numberOfQuestions(3)
                .difficulty(DifficultyLevel.MEDIUM)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(questionRepository.findRandomQuestions(null, "MEDIUM", 3)).thenReturn(List.of(sampleQuestion));
        when(sessionRepository.save(any(InterviewSession.class))).thenAnswer(invocation -> {
            InterviewSession s = invocation.getArgument(0);
            s.setId(100L);
            return s;
        });

        SessionDetailResponse response = sessionService.startSession(1L, request);

        assertNotNull(response);
        assertEquals(SessionStatus.IN_PROGRESS, response.getStatus());
        assertEquals(1, response.getTotalQuestions());
        verify(sessionRepository, times(1)).save(any(InterviewSession.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException if no matching questions exist for session start")
    void startSession_NoQuestions_ThrowsException() {
        StartSessionRequest request = StartSessionRequest.builder()
                .numberOfQuestions(5)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(questionRepository.findRandomQuestions(null, null, 5)).thenReturn(List.of());

        assertThrows(BadRequestException.class, () -> sessionService.startSession(1L, request));
    }

    @Test
    @DisplayName("Should submit answer and evaluate using Spring AI")
    void submitAnswer_Success() {
        SubmitAnswerRequest request = SubmitAnswerRequest.builder()
                .questionId(101L)
                .userAnswer("HashMap uses buckets with linked lists. In Java 8, if bucket size exceeds 8, it converts to balanced tree.")
                .build();

        AiEvaluationResult evalResult = AiEvaluationResult.builder()
                .score(85)
                .feedback("Good answer covering treeification threshold.")
                .improvements(List.of("Mention load factor"))
                .build();

        when(sessionRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(sampleSession));
        when(interviewQuestionRepository.findBySessionIdAndQuestionId(100L, 101L)).thenReturn(Optional.of(sampleInterviewQuestion));
        when(aiEvaluationService.evaluateCandidateAnswer(anyString(), anyString(), anyString(), anyString())).thenReturn(evalResult);

        InterviewQuestionDto dto = sessionService.submitAnswer(1L, 100L, request);

        assertNotNull(dto);
        assertEquals(85, dto.getScore());
        assertEquals("Good answer covering treeification threshold.", dto.getAiFeedback());
        verify(interviewQuestionRepository, times(1)).save(any(InterviewQuestion.class));
    }

    @Test
    @DisplayName("Should calculate average score and complete interview session")
    void completeSession_Success() {
        sampleInterviewQuestion.setScore(90);

        when(sessionRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(sampleSession));
        when(sessionRepository.save(any(InterviewSession.class))).thenAnswer(inv -> inv.getArgument(0));

        SessionDetailResponse response = sessionService.completeSession(1L, 100L);

        assertNotNull(response);
        assertEquals(SessionStatus.COMPLETED, response.getStatus());
        assertEquals(90.0, response.getOverallScore());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when session not found for user")
    void getSessionDetails_NotFound_ThrowsException() {
        when(sessionRepository.findByIdAndUserId(999L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> sessionService.getSessionDetails(1L, 999L));
    }
}
