package com.codecollab.room.service;

import com.codecollab.common.enums.RoomStatus;
import com.codecollab.exception.ConflictException;
import com.codecollab.exception.ResourceNotFoundException;
import com.codecollab.problem.dto.ProblemResponse;
import com.codecollab.problem.service.ProblemService;
import com.codecollab.room.dto.CreateRoomRequest;
import com.codecollab.room.dto.RoomResponse;
import com.codecollab.room.entity.Room;
import com.codecollab.room.entity.RoomParticipant;
import com.codecollab.room.repository.RoomParticipantRepository;
import com.codecollab.room.repository.RoomRepository;
import com.codecollab.user.entity.User;
import com.codecollab.user.service.UserService;
import com.codecollab.util.RoomCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomParticipantRepository participantRepository;
    private final UserService userService;
    private final ProblemService problemService;

    @Transactional
    public RoomResponse create(CreateRoomRequest request, UUID hostId) {
        User host = userService.findEntity(hostId);
        String code;
        do {
            code = RoomCodeGenerator.generate(6);
        } while (roomRepository.findByRoomCode(code).isPresent());

        Room room = Room.builder()
                .roomCode(code)
                .name(request.getName())
                .host(host)
                .language(request.getLanguage())
                .maxParticipants(request.getMaxParticipants())
                .status(RoomStatus.WAITING)
                .sharedCode("")
                .build();

        if (request.getProblemId() != null) {
            room.setProblem(problemService.findEntity(request.getProblemId()));
            room.setSharedCode(defaultStarter(room));
        }

        room = roomRepository.save(room);
        RoomParticipant hostParticipant = RoomParticipant.builder()
                .room(room)
                .user(host)
                .isHost(true)
                .build();
        participantRepository.save(hostParticipant);
        return toResponse(room);
    }

    @Transactional
    public RoomResponse join(String roomCode, UUID userId) {
        Room room = findByCode(roomCode);
        if (room.getStatus() == RoomStatus.CLOSED) {
            throw new ConflictException("Room is closed");
        }
        if (participantRepository.existsByRoomAndUserId(room, userId)) {
            return toResponse(room);
        }
        int count = participantRepository.countByRoom(room);
        if (count >= room.getMaxParticipants()) {
            throw new ConflictException("Room is full");
        }
        User user = userService.findEntity(userId);
        participantRepository.save(RoomParticipant.builder().room(room).user(user).isHost(false).build());
        if (room.getStatus() == RoomStatus.WAITING && count + 1 >= 2) {
            room.setStatus(RoomStatus.ACTIVE);
            roomRepository.save(room);
        }
        return toResponse(room);
    }

    @Transactional
    public void leave(String roomCode, UUID userId) {
        Room room = findByCode(roomCode);
        participantRepository.deleteByRoomAndUserId(room, userId);
        if (participantRepository.countByRoom(room) == 0) {
            room.setStatus(RoomStatus.CLOSED);
            roomRepository.save(room);
        }
    }

    @Transactional(readOnly = true)
    public RoomResponse getByCode(String roomCode) {
        return toResponse(findByCode(roomCode));
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> listMyRooms(UUID userId) {
        return roomRepository.findByHostId(userId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public void updateSharedCode(String roomCode, String code) {
        Room room = findByCode(roomCode);
        room.setSharedCode(code);
        roomRepository.save(room);
    }

    public Room findByCode(String roomCode) {
        return roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomCode));
    }

    private String defaultStarter(Room room) {
        if (room.getProblem() == null) return "";
        return switch (room.getLanguage()) {
            case PYTHON -> room.getProblem().getStarterCodePython() != null ? room.getProblem().getStarterCodePython() : "";
            case CPP -> room.getProblem().getStarterCodeCpp() != null ? room.getProblem().getStarterCodeCpp() : "";
            default -> room.getProblem().getStarterCodeJava() != null ? room.getProblem().getStarterCodeJava() : "";
        };
    }

    private RoomResponse toResponse(Room room) {
        List<RoomParticipant> participants = participantRepository.findByRoom(room);
        ProblemResponse problem = room.getProblem() != null
                ? ProblemResponse.builder()
                    .id(room.getProblem().getId())
                    .title(room.getProblem().getTitle())
                    .description(room.getProblem().getDescription())
                    .difficulty(room.getProblem().getDifficulty())
                    .build()
                : null;

        return RoomResponse.builder()
                .id(room.getId())
                .roomCode(room.getRoomCode())
                .name(room.getName())
                .hostId(room.getHost().getId())
                .hostName(room.getHost().getDisplayName())
                .status(room.getStatus())
                .language(room.getLanguage())
                .sharedCode(room.getSharedCode())
                .maxParticipants(room.getMaxParticipants())
                .participantCount(participants.size())
                .problem(problem)
                .participants(participants.stream().map(p -> RoomResponse.ParticipantDto.builder()
                        .userId(p.getUser().getId())
                        .username(p.getUser().getUsername())
                        .displayName(p.getUser().getDisplayName())
                        .host(p.isHost())
                        .build()).toList())
                .createdAt(room.getCreatedAt())
                .build();
    }
}
