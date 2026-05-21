package com.codecollab.websocket.service;

import com.codecollab.websocket.dto.WsMessage;
import com.codecollab.websocket.session.RoomSessionRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomBroadcastService {

    private final RoomSessionRegistry registry;
    private final ObjectMapper objectMapper;

    public void broadcastToRoom(String roomCode, WsMessage message, String excludeSessionId) {
        String json;
        try {
            json = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            log.error("Failed to serialize WS message", e);
            return;
        }
        TextMessage textMessage = new TextMessage(json);
        for (WebSocketSession session : registry.getRoomSessions(roomCode)) {
            if (excludeSessionId != null && session.getId().equals(excludeSessionId)) {
                continue;
            }
            if (session.isOpen()) {
                try {
                    synchronized (session) {
                        session.sendMessage(textMessage);
                    }
                } catch (Exception e) {
                    log.warn("Failed to send to session {}", session.getId(), e);
                }
            }
        }
    }
}
