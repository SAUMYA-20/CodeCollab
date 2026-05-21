package com.codecollab.problem.dto;

import com.codecollab.common.enums.Difficulty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ProblemResponse {
    private UUID id;
    private String title;
    private String description;
    private Difficulty difficulty;
    private List<String> tags;
    private String constraints;
    private String examples;
    private String starterCodeJava;
    private String starterCodePython;
    private String starterCodeCpp;
    private int timeLimitMs;
    private int memoryLimitMb;
    private Instant createdAt;
}
