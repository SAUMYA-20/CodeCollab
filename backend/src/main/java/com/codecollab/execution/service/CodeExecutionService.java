package com.codecollab.execution.service;

import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;
import com.codecollab.execution.entity.ExecutionLog;
import com.codecollab.execution.factory.ExecutionStrategyFactory;
import com.codecollab.execution.repository.ExecutionLogRepository;
import com.codecollab.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodeExecutionService {

    private final ExecutionStrategyFactory strategyFactory;
    private final ExecutionLogRepository executionLogRepository;
    private final Executor codeExecutionExecutor;

    @Async("codeExecutionExecutor")
    public CompletableFuture<ExecutionResult> runAsync(ExecutionRequest request) {
        return CompletableFuture.supplyAsync(() -> run(request), codeExecutionExecutor);
    }

    public ExecutionResult run(ExecutionRequest request) {
        try {
            ExecutionResult result = strategyFactory
                    .getStrategy(request.getLanguage())
                    .execute(request);
            logExecution(request, result);
            return result;
        } catch (Exception e) {
            log.error("Execution failed", e);
            return ExecutionResult.builder()
                    .stdout("")
                    .stderr(e.getMessage())
                    .exitCode(-1)
                    .verdict(com.codecollab.common.enums.Verdict.RUNTIME_ERROR)
                    .build();
        }
    }

    private void logExecution(ExecutionRequest request, ExecutionResult result) {
        UUID userId = SecurityUtils.getCurrentUser().map(u -> u.getId()).orElse(null);
        if (userId == null) return;
        executionLogRepository.save(ExecutionLog.builder()
                .userId(userId)
                .language(request.getLanguage())
                .stdout(result.getStdout())
                .stderr(result.getStderr())
                .verdict(result.getVerdict())
                .executionTimeMs(result.getExecutionTimeMs())
                .build());
    }
}
