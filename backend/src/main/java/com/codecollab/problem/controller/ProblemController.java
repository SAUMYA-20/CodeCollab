package com.codecollab.problem.controller;

import com.codecollab.common.dto.ApiResponse;
import com.codecollab.common.dto.PageResponse;
import com.codecollab.common.enums.Difficulty;
import com.codecollab.problem.dto.ProblemRequest;
import com.codecollab.problem.dto.ProblemResponse;
import com.codecollab.problem.service.ProblemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/problems")
@RequiredArgsConstructor
@Tag(name = "Problems")
public class ProblemController {

    private final ProblemService problemService;

    @GetMapping
    @Operation(summary = "List published problems")
    public ApiResponse<PageResponse<ProblemResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Difficulty difficulty) {
        return ApiResponse.ok(problemService.listPublished(page, size, difficulty));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get problem by ID")
    public ApiResponse<ProblemResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(problemService.getById(id));
    }
}
