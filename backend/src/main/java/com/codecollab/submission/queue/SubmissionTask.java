package com.codecollab.submission.queue;

import com.codecollab.common.enums.Language;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class SubmissionTask {
    private UUID submissionId;
    private UUID problemId;
    private String code;
    private Language language;
}
