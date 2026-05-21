package com.codecollab.problem.repository;

import com.codecollab.common.enums.Difficulty;
import com.codecollab.problem.entity.Problem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProblemRepository extends JpaRepository<Problem, UUID> {
    Page<Problem> findByPublishedTrue(Pageable pageable);
    Page<Problem> findByPublishedTrueAndDifficulty(Difficulty difficulty, Pageable pageable);
}
