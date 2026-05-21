package com.codecollab.submission.controller;

import com.codecollab.common.dto.ApiResponse;
import com.codecollab.common.dto.PageResponse;
import com.codecollab.submission.dto.SubmissionResponse;
import com.codecollab.submission.dto.SubmitRequest;
import com.codecollab.submission.service.SubmissionService;
import com.codecollab.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
@Tag(name = "Submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    @Operation(summary = "Submit solution for judging")
    public ApiResponse<SubmissionResponse> submit(@Valid @RequestBody SubmitRequest request) {
        return ApiResponse.ok(submissionService.submit(request, SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get submission result")
    public ApiResponse<SubmissionResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(submissionService.getById(id));
    }

    @GetMapping("/history")
    @Operation(summary = "Get submission history for current user")
    public ApiResponse<PageResponse<SubmissionResponse>> history(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(submissionService.history(SecurityUtils.getCurrentUserId(), page, size));
    }
}
