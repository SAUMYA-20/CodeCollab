package com.codecollab.submission.repository;

import com.codecollab.submission.entity.Submission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    Page<Submission> findByUserIdOrderBySubmittedAtDesc(UUID userId, Pageable pageable);
    Page<Submission> findByProblemIdOrderBySubmittedAtDesc(UUID problemId, Pageable pageable);
}
