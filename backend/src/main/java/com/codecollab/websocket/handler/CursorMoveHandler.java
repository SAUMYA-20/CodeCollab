package com.codecollab.websocket.handler;

import com.codecollab.common.enums.WsEventType;
import com.codecollab.websocket.dto.WsMessage;
import com.codecollab.websocket.service.RoomBroadcastService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

@Component
@RequiredArgsConstructor
public class CursorMoveHandler implements WsEventHandler {

    private final RoomBroadcastService broadcastService;

    @Override
    public boolean supports(WsEventType type) {
        return type == WsEventType.CURSOR_MOVE;
    }

    @Override
    public void handle(WebSocketSession session, WsMessage message) {
        broadcastService.broadcastToRoom(message.getRoomCode(), message, session.getId());
    }
}
