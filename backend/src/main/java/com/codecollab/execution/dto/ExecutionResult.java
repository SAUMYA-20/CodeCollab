package com.codecollab.execution.dto;

import com.codecollab.common.enums.Verdict;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExecutionResult {
    private String stdout;
    private String stderr;
    private int exitCode;
    private long executionTimeMs;
    private long memoryUsedKb;
    private Verdict verdict;
}
