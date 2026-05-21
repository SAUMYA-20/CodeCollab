package com.codecollab.problem.service;

import com.codecollab.common.dto.PageResponse;
import com.codecollab.common.enums.Difficulty;
import com.codecollab.exception.ResourceNotFoundException;
import com.codecollab.problem.dto.ProblemRequest;
import com.codecollab.problem.dto.ProblemResponse;
import com.codecollab.problem.entity.Problem;
import com.codecollab.problem.repository.ProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;

    @Transactional(readOnly = true)
    public PageResponse<ProblemResponse> listPublished(int page, int size, Difficulty difficulty) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<Problem> result = difficulty != null
                ? problemRepository.findByPublishedTrueAndDifficulty(difficulty, pageable)
                : problemRepository.findByPublishedTrue(pageable);
        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public ProblemResponse getById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ProblemResponse create(ProblemRequest request) {
        Problem problem = mapRequest(new Problem(), request);
        return toResponse(problemRepository.save(problem));
    }

    @Transactional
    public ProblemResponse update(UUID id, ProblemRequest request) {
        Problem problem = findEntity(id);
        mapRequest(problem, request);
        return toResponse(problemRepository.save(problem));
    }

    @Transactional
    public void delete(UUID id) {
        problemRepository.delete(findEntity(id));
    }

    public Problem findEntity(UUID id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found: " + id));
    }

    private Problem mapRequest(Problem problem, ProblemRequest request) {
        problem.setTitle(request.getTitle());
        problem.setDescription(request.getDescription());
        problem.setDifficulty(request.getDifficulty());
        problem.setTags(request.getTags() != null ? request.getTags() : problem.getTags());
        problem.setConstraints(request.getConstraints());
        problem.setExamples(request.getExamples());
        problem.setStarterCodeJava(request.getStarterCodeJava());
        problem.setStarterCodePython(request.getStarterCodePython());
        problem.setStarterCodeCpp(request.getStarterCodeCpp());
        problem.setTimeLimitMs(request.getTimeLimitMs());
        problem.setMemoryLimitMb(request.getMemoryLimitMb());
        problem.setPublished(request.isPublished());
        return problem;
    }

    private PageResponse<ProblemResponse> toPageResponse(Page<Problem> page) {
        return PageResponse.<ProblemResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private ProblemResponse toResponse(Problem p) {
        return ProblemResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .difficulty(p.getDifficulty())
                .tags(p.getTags())
                .constraints(p.getConstraints())
                .examples(p.getExamples())
                .starterCodeJava(p.getStarterCodeJava())
                .starterCodePython(p.getStarterCodePython())
                .starterCodeCpp(p.getStarterCodeCpp())
                .timeLimitMs(p.getTimeLimitMs())
                .memoryLimitMb(p.getMemoryLimitMb())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
