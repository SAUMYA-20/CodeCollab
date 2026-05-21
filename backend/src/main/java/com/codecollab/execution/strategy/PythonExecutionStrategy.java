package com.codecollab.execution.strategy;

import com.codecollab.common.enums.Language;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;
import com.codecollab.execution.sandbox.CodeSandbox;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PythonExecutionStrategy implements LanguageExecutionStrategy {

    private final CodeSandbox codeSandbox;

    @Override
    public Language supportedLanguage() {
        return Language.PYTHON;
    }

    @Override
    public ExecutionResult execute(ExecutionRequest request) throws Exception {
        return codeSandbox.execute(request, Language.PYTHON);
    }
}
