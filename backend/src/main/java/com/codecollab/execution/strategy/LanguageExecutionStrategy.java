package com.codecollab.execution.strategy;

import com.codecollab.common.enums.Language;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;

public interface LanguageExecutionStrategy {
    Language supportedLanguage();
    ExecutionResult execute(ExecutionRequest request) throws Exception;
}
