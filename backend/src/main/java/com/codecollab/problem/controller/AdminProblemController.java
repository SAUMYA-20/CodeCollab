package com.codecollab.problem.controller;

import com.codecollab.common.dto.ApiResponse;
import com.codecollab.problem.dto.ProblemRequest;
import com.codecollab.problem.dto.ProblemResponse;
import com.codecollab.problem.service.ProblemService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/problems")
@RequiredArgsConstructor
@Tag(name = "Admin Problems")
public class AdminProblemController {

    private final ProblemService problemService;

    @PostMapping
    public ApiResponse<ProblemResponse> create(@Valid @RequestBody ProblemRequest request) {
        return ApiResponse.ok(problemService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProblemResponse> update(@PathVariable UUID id, @Valid @RequestBody ProblemRequest request) {
        return ApiResponse.ok(problemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        problemService.delete(id);
        return ApiResponse.ok("Deleted", null);
    }
}
