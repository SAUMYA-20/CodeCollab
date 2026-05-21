package com.codecollab.execution.sandbox;

import com.codecollab.common.enums.Language;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;

public interface CodeSandbox {

    ExecutionResult execute(ExecutionRequest request, Language language) throws Exception;
}
