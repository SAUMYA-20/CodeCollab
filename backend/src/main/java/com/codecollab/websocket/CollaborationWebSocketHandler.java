package com.codecollab.websocket;

import com.codecollab.common.enums.WsEventType;
import com.codecollab.room.service.RoomService;
import com.codecollab.security.JwtTokenProvider;
import com.codecollab.user.repository.UserRepository;
import com.codecollab.websocket.dto.WsMessage;
import com.codecollab.websocket.handler.WsEventHandler;
import com.codecollab.websocket.service.RoomBroadcastService;
import com.codecollab.websocket.session.RoomSessionRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CollaborationWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final RoomSessionRegistry registry;
    private final RoomBroadcastService broadcastService;
    private final RoomService roomService;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final List<WsEventHandler> eventHandlers;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = getQueryParam(session, "token");
        String roomCode = getQueryParam(session, "roomCode");
        if (!StringUtils.hasText(token) || !jwtTokenProvider.validateToken(token)) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Unauthorized"));
            return;
        }
        UUID userId = jwtTokenProvider.getUserIdFromToken(token);
        var user = userRepository.findById(userId).orElse(null);
        if (user == null || !StringUtils.hasText(roomCode)) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Invalid session"));
            return;
        }

        session.getAttributes().put("userId", userId);
        session.getAttributes().put("username", user.getUsername());
        session.getAttributes().put("roomCode", roomCode);
        registry.register(roomCode, session.getId(), session, userId);

        roomService.join(roomCode, userId);

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId.toString());
        payload.put("username", user.getUsername());
        payload.put("displayName", user.getDisplayName());
        payload.put("sharedCode", roomService.getByCode(roomCode).getSharedCode());

        WsMessage joinMsg = WsMessage.builder()
                .type(WsEventType.ROOM_JOIN)
                .roomCode(roomCode)
                .userId(userId.toString())
                .username(user.getUsername())
                .payload(payload)
                .timestamp(System.currentTimeMillis())
                .build();
        broadcastService.broadcastToRoom(roomCode, joinMsg, session.getId());
        log.info("User {} joined room {} via WebSocket", user.getUsername(), roomCode);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        WsMessage wsMessage = objectMapper.readValue(message.getPayload(), WsMessage.class);
        UUID userId = (UUID) session.getAttributes().get("userId");
        String username = (String) session.getAttributes().get("username");
        wsMessage.setUserId(userId.toString());
        wsMessage.setUsername(username);
        wsMessage.setTimestamp(System.currentTimeMillis());

        if (wsMessage.getRoomCode() == null) {
            wsMessage.setRoomCode((String) session.getAttributes().get("roomCode"));
        }

        for (WsEventHandler handler : eventHandlers) {
            if (handler.supports(wsMessage.getType())) {
                handler.handle(session, wsMessage);
                return;
            }
        }
        log.warn("Unhandled WS event type: {}", wsMessage.getType());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String roomCode = (String) session.getAttributes().get("roomCode");
        UUID userId = (UUID) session.getAttributes().get("userId");
        String username = (String) session.getAttributes().get("username");
        if (roomCode != null) {
            registry.unregister(roomCode, session.getId());
            if (userId != null) {
                roomService.leave(roomCode, userId);
                WsMessage leaveMsg = WsMessage.builder()
                        .type(WsEventType.ROOM_LEAVE)
                        .roomCode(roomCode)
                        .userId(userId.toString())
                        .username(username)
                        .timestamp(System.currentTimeMillis())
                        .build();
                broadcastService.broadcastToRoom(roomCode, leaveMsg, null);
            }
        }
    }

    private String getQueryParam(WebSocketSession session, String name) {
        var uri = UriComponentsBuilder.fromUri(session.getUri()).build();
        return uri.getQueryParams().getFirst(name);
    }
}
