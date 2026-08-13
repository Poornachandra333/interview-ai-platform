package com.interviewai.platform.modules.interview.controller;

import com.interviewai.platform.common.api.ApiResponse;
import com.interviewai.platform.common.api.PageResponse;
import com.interviewai.platform.common.utils.SecurityUtils;
import com.interviewai.platform.modules.ai.dto.GeneratedQuestionDto;
import com.interviewai.platform.modules.ai.dto.HintResponse;
import com.interviewai.platform.modules.interview.dto.*;
import com.interviewai.platform.modules.interview.service.InterviewSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interviews")
@RequiredArgsConstructor
@Tag(name = "Interview Sessions & AI Engine", description = "Endpoints for mock interview sessions, Spring AI evaluations, hints, and question generation")
public class InterviewSessionController {

    private final InterviewSessionService interviewSessionService;

    @PostMapping("/start")
    @Operation(summary = "Start new interview session", description = "Generates N random interview questions based on optional category/difficulty filters")
    public ResponseEntity<ApiResponse<SessionDetailResponse>> startSession(@Valid @RequestBody StartSessionRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        SessionDetailResponse response = interviewSessionService.startSession(currentUserId, request);
        return new ResponseEntity<>(ApiResponse.success("Interview session started", response), HttpStatus.CREATED);
    }

    @PostMapping("/{sessionId}/submit")
    @Operation(summary = "Submit answer for AI evaluation", description = "Records candidate answer and invokes Spring AI Engine to grade response and generate feedback")
    public ResponseEntity<ApiResponse<InterviewQuestionDto>> submitAnswer(
            @PathVariable Long sessionId,
            @Valid @RequestBody SubmitAnswerRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        InterviewQuestionDto response = interviewSessionService.submitAnswer(currentUserId, sessionId, request);
        return ResponseEntity.ok(ApiResponse.success("Answer evaluated and recorded successfully", response));
    }

    @PostMapping("/{sessionId}/complete")
    @Operation(summary = "Complete interview session", description = "Finalizes the session and computes overall candidate score")
    public ResponseEntity<ApiResponse<SessionDetailResponse>> completeSession(@PathVariable Long sessionId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        SessionDetailResponse response = interviewSessionService.completeSession(currentUserId, sessionId);
        return ResponseEntity.ok(ApiResponse.success("Interview session completed", response));
    }

    @GetMapping("/{sessionId}/questions/{questionId}/hint")
    @Operation(summary = "Get AI-generated hint", description = "Uses Spring AI to generate a contextual hint for a specific question")
    public ResponseEntity<ApiResponse<HintResponse>> getQuestionHint(
            @PathVariable Long sessionId,
            @PathVariable Long questionId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        HintResponse hint = interviewSessionService.getQuestionHint(currentUserId, sessionId, questionId);
        return ResponseEntity.ok(ApiResponse.success(hint));
    }

    @PostMapping("/questions/{questionId}/similar")
    @Operation(summary = "Generate similar question via AI", description = "Uses Spring AI to generate a new interview question similar to the specified target")
    public ResponseEntity<ApiResponse<GeneratedQuestionDto>> generateSimilarQuestion(@PathVariable Long questionId) {
        GeneratedQuestionDto generated = interviewSessionService.generateSimilarQuestion(questionId);
        return ResponseEntity.ok(ApiResponse.success(generated));
    }

    @GetMapping
    @Operation(summary = "Get user interview session history", description = "Retrieves paginated history of mock interviews for the authenticated user")
    public ResponseEntity<ApiResponse<PageResponse<SessionResponse>>> getUserSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<SessionResponse> response = interviewSessionService.getUserSessions(currentUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{sessionId}")
    @Operation(summary = "Get interview session details", description = "Retrieves complete session details including questions, answers, and AI feedback")
    public ResponseEntity<ApiResponse<SessionDetailResponse>> getSessionDetails(@PathVariable Long sessionId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        SessionDetailResponse response = interviewSessionService.getSessionDetails(currentUserId, sessionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
