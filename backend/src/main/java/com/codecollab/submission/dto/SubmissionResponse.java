package com.codecollab.submission.dto;

import com.codecollab.common.enums.Language;
import com.codecollab.common.enums.Verdict;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class SubmissionResponse {
    private UUID id;
    private UUID problemId;
    private String problemTitle;
    private Language language;
    private Verdict verdict;
    private int passedTests;
    private int totalTests;
    private long executionTimeMs;
    private String errorMessage;
    private Instant submittedAt;
}
