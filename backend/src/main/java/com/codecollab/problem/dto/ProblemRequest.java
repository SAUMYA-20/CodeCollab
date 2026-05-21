package com.codecollab.problem.dto;

import com.codecollab.common.enums.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ProblemRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotNull
    private Difficulty difficulty;

    private List<String> tags;
    private String constraints;
    private String examples;
    private String starterCodeJava;
    private String starterCodePython;
    private String starterCodeCpp;
    private int timeLimitMs = 2000;
    private int memoryLimitMb = 256;
    private boolean published = true;
}
