package com.codecollab.room.dto;

import com.codecollab.common.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateRoomRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    private UUID problemId;

    private Language language = Language.JAVA;

    private int maxParticipants = 6;
}
