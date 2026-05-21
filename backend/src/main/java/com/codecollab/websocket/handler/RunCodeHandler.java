package com.codecollab.websocket.handler;

import com.codecollab.common.enums.Language;
import com.codecollab.common.enums.WsEventType;
import com.codecollab.execution.dto.ExecutionRequest;
import com.codecollab.execution.service.CodeExecutionService;
import com.codecollab.websocket.dto.WsMessage;
import com.codecollab.websocket.service.RoomBroadcastService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RunCodeHandler implements WsEventHandler {

    private final CodeExecutionService executionService;
    private final RoomBroadcastService broadcastService;

    @Override
    public boolean supports(WsEventType type) {
        return type == WsEventType.RUN_CODE;
    }

    @Override
    public void handle(WebSocketSession session, WsMessage message) {
        Map<String, Object> payload = message.getPayload();
        String code = (String) payload.get("code");
        String input = (String) payload.getOrDefault("input", "");
        String langStr = (String) payload.getOrDefault("language", "JAVA");
        Language language = Language.valueOf(langStr.toUpperCase());

        ExecutionRequest request = ExecutionRequest.builder()
                .code(code)
                .language(language)
                .stdin(input)
                .timeLimitMs(5000)
                .memoryLimitMb(256)
                .build();

        executionService.runAsync(request).thenAccept(result -> {
            Map<String, Object> outPayload = new HashMap<>();
            outPayload.put("stdout", result.getStdout());
            outPayload.put("stderr", result.getStderr());
            outPayload.put("exitCode", result.getExitCode());
            outPayload.put("executionTimeMs", result.getExecutionTimeMs());

            WsMessage out = WsMessage.builder()
                    .type(WsEventType.CONSOLE_OUTPUT)
                    .roomCode(message.getRoomCode())
                    .userId(message.getUserId())
                    .username(message.getUsername())
                    .payload(outPayload)
                    .timestamp(System.currentTimeMillis())
                    .build();
            broadcastService.broadcastToRoom(message.getRoomCode(), out, null);
        });
    }
}
