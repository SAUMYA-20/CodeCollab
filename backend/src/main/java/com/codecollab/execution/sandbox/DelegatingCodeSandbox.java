package com.codecollab.execution.sandbox;

import com.codecollab.common.enums.Language;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
@RequiredArgsConstructor
public class DelegatingCodeSandbox implements CodeSandbox {

    private final DockerSandboxExecutor dockerSandboxExecutor;
    private final LocalSandboxExecutor localSandboxExecutor;

    @Value("${app.docker.enabled:false}")
    private boolean dockerEnabled;

    @Override
    public ExecutionResult execute(ExecutionRequest request, Language language) throws Exception {
        if (dockerEnabled) {
            return dockerSandboxExecutor.execute(request, language);
        }
        return localSandboxExecutor.execute(request, language);
    }
}
