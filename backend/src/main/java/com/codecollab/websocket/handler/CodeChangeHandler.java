package com.codecollab.websocket.handler;

import com.codecollab.common.enums.WsEventType;
import com.codecollab.room.service.RoomService;
import com.codecollab.websocket.dto.WsMessage;
import com.codecollab.websocket.service.RoomBroadcastService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

@Component
@RequiredArgsConstructor
public class CodeChangeHandler implements WsEventHandler {

    private final RoomBroadcastService broadcastService;
    private final RoomService roomService;

    @Override
    public boolean supports(WsEventType type) {
        return type == WsEventType.CODE_CHANGE;
    }

    @Override
    public void handle(WebSocketSession session, WsMessage message) {
        String code = (String) message.getPayload().get("code");
        if (code != null) {
            roomService.updateSharedCode(message.getRoomCode(), code);
        }
        broadcastService.broadcastToRoom(message.getRoomCode(), message, session.getId());
    }
}
