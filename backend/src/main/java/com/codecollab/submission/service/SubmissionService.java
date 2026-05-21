package com.codecollab.submission.service;

import com.codecollab.common.dto.PageResponse;
import com.codecollab.common.enums.Verdict;
import com.codecollab.exception.ResourceNotFoundException;
import com.codecollab.problem.service.ProblemService;
import com.codecollab.submission.dto.SubmissionResponse;
import com.codecollab.submission.dto.SubmitRequest;
import com.codecollab.submission.entity.Submission;
import com.codecollab.submission.queue.SubmissionQueue;
import com.codecollab.submission.queue.SubmissionTask;
import com.codecollab.submission.repository.SubmissionRepository;
import com.codecollab.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final UserService userService;
    private final ProblemService problemService;
    private final SubmissionQueue submissionQueue;

    @Transactional
    public SubmissionResponse submit(SubmitRequest request, UUID userId) {
        Submission submission = Submission.builder()
                .user(userService.findEntity(userId))
                .problem(problemService.findEntity(request.getProblemId()))
                .code(request.getCode())
                .language(request.getLanguage())
                .verdict(Verdict.PENDING)
                .build();
        submission = submissionRepository.save(submission);

        try {
            submissionQueue.enqueue(SubmissionTask.builder()
                    .submissionId(submission.getId())
                    .problemId(request.getProblemId())
                    .code(request.getCode())
                    .language(request.getLanguage())
                    .build());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Submission queue full");
        }

        return toResponse(submission);
    }

    @Transactional(readOnly = true)
    public SubmissionResponse getById(UUID id) {
        return toResponse(submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found")));
    }

    @Transactional(readOnly = true)
    public PageResponse<SubmissionResponse> history(UUID userId, int page, int size) {
        Page<Submission> result = submissionRepository
                .findByUserIdOrderBySubmittedAtDesc(userId, PageRequest.of(page, size));
        return PageResponse.<SubmissionResponse>builder()
                .content(result.getContent().stream().map(this::toResponse).toList())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    private SubmissionResponse toResponse(Submission s) {
        return SubmissionResponse.builder()
                .id(s.getId())
                .problemId(s.getProblem().getId())
                .problemTitle(s.getProblem().getTitle())
                .language(s.getLanguage())
                .verdict(s.getVerdict())
                .passedTests(s.getPassedTests())
                .totalTests(s.getTotalTests())
                .executionTimeMs(s.getExecutionTimeMs())
                .errorMessage(s.getErrorMessage())
                .submittedAt(s.getSubmittedAt())
                .build();
    }
}
