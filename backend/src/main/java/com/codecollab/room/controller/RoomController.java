package com.codecollab.room.controller;

import com.codecollab.common.dto.ApiResponse;
import com.codecollab.room.dto.CreateRoomRequest;
import com.codecollab.room.dto.RoomResponse;
import com.codecollab.room.service.RoomService;
import com.codecollab.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
@Tag(name = "Rooms")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @Operation(summary = "Create a new coding room")
    public ApiResponse<RoomResponse> create(@Valid @RequestBody CreateRoomRequest request) {
        return ApiResponse.ok(roomService.create(request, SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/{code}/join")
    @Operation(summary = "Join room by code")
    public ApiResponse<RoomResponse> join(@PathVariable String code) {
        return ApiResponse.ok(roomService.join(code, SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/{code}/leave")
    @Operation(summary = "Leave room")
    public ApiResponse<Void> leave(@PathVariable String code) {
        roomService.leave(code, SecurityUtils.getCurrentUserId());
        return ApiResponse.ok("Left room", null);
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get room details")
    public ApiResponse<RoomResponse> get(@PathVariable String code) {
        return ApiResponse.ok(roomService.getByCode(code));
    }

    @GetMapping("/mine")
    @Operation(summary = "List rooms created by current user")
    public ApiResponse<List<RoomResponse>> mine() {
        return ApiResponse.ok(roomService.listMyRooms(SecurityUtils.getCurrentUserId()));
    }
}
