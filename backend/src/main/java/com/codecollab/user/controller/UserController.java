package com.codecollab.user.controller;

import com.codecollab.common.dto.ApiResponse;
import com.codecollab.user.dto.UserResponse;
import com.codecollab.user.service.UserService;
import com.codecollab.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.ok(userService.getById(SecurityUtils.getCurrentUserId()));
    }
}
