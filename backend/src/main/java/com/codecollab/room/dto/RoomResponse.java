package com.codecollab.room.dto;

import com.codecollab.common.enums.Language;
import com.codecollab.common.enums.RoomStatus;
import com.codecollab.problem.dto.ProblemResponse;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class RoomResponse {
    private UUID id;
    private String roomCode;
    private String name;
    private UUID hostId;
    private String hostName;
    private RoomStatus status;
    private Language language;
    private String sharedCode;
    private int maxParticipants;
    private int participantCount;
    private ProblemResponse problem;
    private List<ParticipantDto> participants;
    private Instant createdAt;

    @Data
    @Builder
    public static class ParticipantDto {
        private UUID userId;
        private String username;
        private String displayName;
        private boolean host;
    }
}
