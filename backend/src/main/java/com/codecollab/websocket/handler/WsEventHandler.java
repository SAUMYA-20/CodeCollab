package com.codecollab.websocket.handler;

import com.codecollab.websocket.dto.WsMessage;
import org.springframework.web.socket.WebSocketSession;

public interface WsEventHandler {
    boolean supports(com.codecollab.common.enums.WsEventType type);
    void handle(WebSocketSession session, WsMessage message);
}
