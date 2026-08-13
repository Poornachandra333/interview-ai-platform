package com.interviewai.platform.modules.dashboard.controller;

import com.interviewai.platform.common.api.ApiResponse;
import com.interviewai.platform.common.utils.SecurityUtils;
import com.interviewai.platform.modules.dashboard.dto.DashboardSummaryDto;
import com.interviewai.platform.modules.dashboard.dto.TopicPerformanceDto;
import com.interviewai.platform.modules.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard & Analytics", description = "Endpoints for candidate performance metrics, weak/strong topic insights, and session analytics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get candidate dashboard summary", description = "Returns aggregated candidate stats including total interviews, average score, weak topics, and strong topics")
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getDashboardSummary() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        DashboardSummaryDto summary = dashboardService.getCandidateDashboardSummary(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/topics")
    @Operation(summary = "Get topic performance breakdown", description = "Returns per-category performance metrics and mastery levels")
    public ResponseEntity<ApiResponse<List<TopicPerformanceDto>>> getTopicPerformances() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<TopicPerformanceDto> topics = dashboardService.getTopicPerformances(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(topics));
    }
}
