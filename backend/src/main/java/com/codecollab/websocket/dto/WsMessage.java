package com.codecollab.websocket.dto;

import com.codecollab.common.enums.WsEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WsMessage {
    private WsEventType type;
    private String roomCode;
    private String userId;
    private String username;
    private Map<String, Object> payload;
    private long timestamp;
}
