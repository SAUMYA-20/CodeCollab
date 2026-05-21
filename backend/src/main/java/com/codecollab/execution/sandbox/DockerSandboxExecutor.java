package com.codecollab.execution.sandbox;

import com.codecollab.common.enums.Language;
import com.codecollab.common.enums.Verdict;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class DockerSandboxExecutor implements CodeSandbox {

    @Override
    public ExecutionResult execute(ExecutionRequest request, Language language) throws Exception {
        return switch (language) {
            case JAVA -> runDocker(request, "eclipse-temurin:17-jdk-alpine",
                    buildJavaCommand(wrapJavaMain(request.getCode())));
            case PYTHON -> runDocker(request, "python:3.11-alpine",
                    new String[]{"sh", "-c", "echo '" + escape(request.getCode()) + "' > main.py && python main.py"});
            case CPP -> runDocker(request, "gcc:13",
                    new String[]{"sh", "-c",
                            "echo '" + escape(request.getCode()) + "' > main.cpp && g++ -o main main.cpp && ./main"});
        };
    }

    private ExecutionResult runDocker(ExecutionRequest request, String image, String[] command) throws Exception {
        long start = System.currentTimeMillis();
        ProcessBuilder pb = new ProcessBuilder(buildDockerCommand(image, command, request.getMemoryLimitMb()));
        pb.redirectErrorStream(false);
        Process process = pb.start();

        if (request.getStdin() != null && !request.getStdin().isBlank()) {
            try (OutputStream os = process.getOutputStream()) {
                os.write(request.getStdin().getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
        }

        boolean finished = process.waitFor(request.getTimeLimitMs(), TimeUnit.MILLISECONDS);
        long elapsed = System.currentTimeMillis() - start;

        if (!finished) {
            process.destroyForcibly();
            return ExecutionResult.builder()
                    .stdout("")
                    .stderr("Time limit exceeded")
                    .exitCode(-1)
                    .executionTimeMs(elapsed)
                    .verdict(Verdict.TIME_LIMIT_EXCEEDED)
                    .build();
        }

        String stdout = readStream(process.getInputStream());
        String stderr = readStream(process.getErrorStream());
        int exitCode = process.exitValue();

        Verdict verdict = exitCode == 0 ? Verdict.ACCEPTED
                : (stderr.contains("error") || stderr.contains("Error") ? Verdict.COMPILATION_ERROR : Verdict.RUNTIME_ERROR);

        return ExecutionResult.builder()
                .stdout(stdout)
                .stderr(stderr)
                .exitCode(exitCode)
                .executionTimeMs(elapsed)
                .verdict(verdict)
                .build();
    }

    private String[] buildJavaCommand(String code) {
        return new String[]{"sh", "-c",
                "echo '" + escape(code) + "' > Main.java && javac Main.java && java Main"};
    }

    private String[] buildDockerCommand(String image, String[] command, int memoryLimitMb) {
        return new String[]{
                "docker", "run", "--rm",
                "--network", "none",
                "--memory", memoryLimitMb + "m",
                "--cpus", "1",
                "--pids-limit", "50",
                image,
                command[0], command[1], command[2]
        };
    }

    private String wrapJavaMain(String code) {
        if (code.contains("public class")) {
            return code;
        }
        return "public class Main {\n    public static void main(String[] args) {\n" + code + "\n    }\n}";
    }

    private String escape(String s) {
        return s.replace("'", "'\\''");
    }

    private String readStream(InputStream stream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString().trim();
        }
    }
}
