package com.codecollab.submission.dto;

import com.codecollab.common.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class SubmitRequest {

    @NotNull
    private UUID problemId;

    @NotBlank
    private String code;

    @NotNull
    private Language language;
}
