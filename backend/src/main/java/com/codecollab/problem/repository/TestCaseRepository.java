package com.codecollab.problem.repository;

import com.codecollab.problem.entity.Problem;
import com.codecollab.problem.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TestCaseRepository extends JpaRepository<TestCase, UUID> {
    List<TestCase> findByProblemOrderByOrderIndexAsc(Problem problem);
    List<TestCase> findByProblemAndHiddenFalseOrderByOrderIndexAsc(Problem problem);
}
