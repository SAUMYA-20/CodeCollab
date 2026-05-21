package com.codecollab.execution.controller;

import com.codecollab.common.dto.ApiResponse;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;
import com.codecollab.execution.service.CodeExecutionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/execution")
@RequiredArgsConstructor
@Tag(name = "Code Execution")
public class ExecutionController {

    private final CodeExecutionService executionService;

    @PostMapping("/run")
    @Operation(summary = "Run code synchronously")
    public ApiResponse<ExecutionResult> run(@Valid @RequestBody ExecutionRequest request) {
        return ApiResponse.ok(executionService.run(request));
    }
}
