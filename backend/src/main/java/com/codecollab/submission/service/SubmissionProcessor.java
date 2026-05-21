package com.codecollab.submission.service;

import com.codecollab.common.enums.Verdict;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.dto.ExecutionResult;
import com.codecollab.execution.service.CodeExecutionService;
import com.codecollab.problem.entity.Problem;
import com.codecollab.problem.entity.TestCase;
import com.codecollab.problem.repository.TestCaseRepository;
import com.codecollab.submission.entity.Submission;
import com.codecollab.submission.queue.SubmissionQueue;
import com.codecollab.submission.queue.SubmissionTask;
import com.codecollab.submission.repository.SubmissionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubmissionProcessor {

    private final SubmissionQueue submissionQueue;
    private final SubmissionRepository submissionRepository;
    private final TestCaseRepository testCaseRepository;
    private final CodeExecutionService codeExecutionService;

    private final ExecutorService consumerPool = Executors.newFixedThreadPool(4);

    @PostConstruct
    public void startConsumers() {
        for (int i = 0; i < 4; i++) {
            consumerPool.submit(this::consumeLoop);
        }
    }

    private void consumeLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                SubmissionTask task = submissionQueue.take();
                process(task);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("Submission processing error", e);
            }
        }
    }

    private void process(SubmissionTask task) {
        Submission submission = submissionRepository.findById(task.getSubmissionId()).orElse(null);
        if (submission == null) return;

        Problem problem = submission.getProblem();
        List<TestCase> testCases = testCaseRepository.findByProblemOrderByOrderIndexAsc(problem);
        int passed = 0;
        long totalTime = 0;
        String error = null;
        Verdict finalVerdict = Verdict.ACCEPTED;

        submission.setVerdict(Verdict.RUNNING);
        submission.setTotalTests(testCases.size());
        submissionRepository.save(submission);

        for (TestCase tc : testCases) {
            ExecutionRequest req = ExecutionRequest.builder()
                    .code(task.getCode())
                    .language(task.getLanguage())
                    .stdin(tc.getInput())
                    .timeLimitMs(problem.getTimeLimitMs())
                    .memoryLimitMb(problem.getMemoryLimitMb())
                    .build();
            ExecutionResult result = codeExecutionService.run(req);
            totalTime += result.getExecutionTimeMs();

            if (result.getVerdict() == Verdict.TIME_LIMIT_EXCEEDED) {
                finalVerdict = Verdict.TIME_LIMIT_EXCEEDED;
                error = "Time limit exceeded";
                break;
            }
            if (result.getVerdict() != Verdict.ACCEPTED) {
                finalVerdict = result.getVerdict();
                error = result.getStderr();
                break;
            }
            String actual = normalize(result.getStdout());
            String expected = normalize(tc.getExpectedOutput());
            if (!actual.equals(expected)) {
                finalVerdict = Verdict.WRONG_ANSWER;
                error = "Expected: " + expected + ", Got: " + actual;
                break;
            }
            passed++;
        }

        submission.setPassedTests(passed);
        submission.setTotalTests(testCases.size());
        submission.setVerdict(finalVerdict);
        submission.setExecutionTimeMs(totalTime);
        submission.setErrorMessage(error);
        submissionRepository.save(submission);
        log.info("Submission {} judged: {}", submission.getId(), finalVerdict);
    }

    private String normalize(String s) {
        if (s == null) return "";
        return s.strip().replaceAll("\\r\\n", "\n");
    }
}
