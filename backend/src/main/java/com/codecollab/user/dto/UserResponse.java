package com.codecollab.user.dto;

import com.codecollab.common.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class UserResponse {
    private UUID id;
    private String username;
    private String email;
    private String displayName;
    private Role role;
    private Instant createdAt;
}
