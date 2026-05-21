package com.codecollab.execution.dto;

import com.codecollab.common.enums.Language;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExecutionRequest {
    private String code;
    private Language language;
    private String stdin;
    private int timeLimitMs;
    private int memoryLimitMb;
}
