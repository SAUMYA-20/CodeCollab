package com.codecollab.execution.sandbox;

import com.codecollab.common.enums.Language;
import com.codecollab.common.enums.Verdict;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@Slf4j
@Component
public class LocalSandboxExecutor implements CodeSandbox {

    private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase().contains("win");

    @Override
    public ExecutionResult execute(ExecutionRequest request, Language language) throws Exception {
        return switch (language) {
            case JAVA -> runJava(request);
            case PYTHON -> runPython(request);
            case CPP -> runCpp(request);
        };
    }

    private ExecutionResult runJava(ExecutionRequest request) throws Exception {
        Path workDir = Files.createTempDirectory("codecollab-java-");
        try {
            Files.writeString(workDir.resolve("Main.java"), wrapJavaMain(request.getCode()), StandardCharsets.UTF_8);
            ExecutionResult compile = runProcess(workDir, List.of("javac", "Main.java"), "", request.getTimeLimitMs());
            if (compile.getExitCode() != 0) {
                return withVerdict(compile, Verdict.COMPILATION_ERROR);
            }
            return runProcess(workDir,
                    List.of("java", "-cp", workDir.toAbsolutePath().toString(), "Main"),
                    request.getStdin(),
                    request.getTimeLimitMs());
        } finally {
            deleteDirectory(workDir);
        }
    }

    private ExecutionResult runPython(ExecutionRequest request) throws Exception {
        Path workDir = Files.createTempDirectory("codecollab-python-");
        try {
            Files.writeString(workDir.resolve("main.py"), request.getCode(), StandardCharsets.UTF_8);
            List<String> command = List.of(pythonCommand(), "main.py");
            return runProcess(workDir, command, request.getStdin(), request.getTimeLimitMs());
        } finally {
            deleteDirectory(workDir);
        }
    }

    private ExecutionResult runCpp(ExecutionRequest request) throws Exception {
        Path workDir = Files.createTempDirectory("codecollab-cpp-");
        String binary = WINDOWS ? "main.exe" : "main";
        try {
            Files.writeString(workDir.resolve("main.cpp"), request.getCode(), StandardCharsets.UTF_8);
            ExecutionResult compile = runProcess(workDir,
                    List.of("g++", "-O2", "-o", binary, "main.cpp"),
                    "",
                    request.getTimeLimitMs());
            if (compile.getExitCode() != 0) {
                return withVerdict(compile, Verdict.COMPILATION_ERROR);
            }
            return runProcess(workDir, List.of(workDir.resolve(binary).toString()), request.getStdin(), request.getTimeLimitMs());
        } finally {
            deleteDirectory(workDir);
        }
    }

    private ExecutionResult runProcess(Path workDir, List<String> command, String stdin, int timeLimitMs)
            throws Exception {
        long start = System.currentTimeMillis();
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workDir.toFile());
        pb.redirectErrorStream(false);
        Process process = pb.start();

        if (stdin != null && !stdin.isBlank()) {
            try (OutputStream os = process.getOutputStream()) {
                os.write(stdin.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
        }

        boolean finished = process.waitFor(timeLimitMs, TimeUnit.MILLISECONDS);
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
                : (stderr.toLowerCase().contains("error") ? Verdict.COMPILATION_ERROR : Verdict.RUNTIME_ERROR);

        return ExecutionResult.builder()
                .stdout(stdout)
                .stderr(stderr)
                .exitCode(exitCode)
                .executionTimeMs(elapsed)
                .verdict(verdict)
                .build();
    }

    private String pythonCommand() {
        return WINDOWS ? "python" : "python3";
    }

    private String wrapJavaMain(String code) {
        if (code.contains("public class")) {
            return code;
        }
        return "public class Main {\n    public static void main(String[] args) {\n" + code + "\n    }\n}";
    }

    private ExecutionResult withVerdict(ExecutionResult result, Verdict verdict) {
        return ExecutionResult.builder()
                .stdout(result.getStdout())
                .stderr(result.getStderr())
                .exitCode(result.getExitCode())
                .executionTimeMs(result.getExecutionTimeMs())
                .verdict(verdict)
                .build();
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

    private void deleteDirectory(Path dir) {
        try (Stream<Path> paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    log.warn("Failed to delete {}", path, e);
                }
            });
        } catch (IOException e) {
            log.warn("Failed to clean temp dir {}", dir, e);
        }
    }
}
