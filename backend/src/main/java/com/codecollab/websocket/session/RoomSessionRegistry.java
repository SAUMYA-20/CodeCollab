package com.codecollab.websocket.session;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class RoomSessionRegistry {

    private final ConcurrentHashMap<String, ConcurrentHashMap<String, WebSocketSession>> roomSessions =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, UUID> sessionUserMap = new ConcurrentHashMap<>();

    public void register(String roomCode, String wsSessionId, WebSocketSession session, UUID userId) {
        roomSessions.computeIfAbsent(roomCode, k -> new ConcurrentHashMap<>())
                .put(wsSessionId, session);
        sessionUserMap.put(wsSessionId, userId);
    }

    public void unregister(String roomCode, String wsSessionId) {
        ConcurrentHashMap<String, WebSocketSession> sessions = roomSessions.get(roomCode);
        if (sessions != null) {
            sessions.remove(wsSessionId);
            if (sessions.isEmpty()) {
                roomSessions.remove(roomCode);
            }
        }
        sessionUserMap.remove(wsSessionId);
    }

    public Set<WebSocketSession> getRoomSessions(String roomCode) {
        ConcurrentHashMap<String, WebSocketSession> sessions = roomSessions.get(roomCode);
        if (sessions == null) return Set.of();
        return Set.copyOf(sessions.values());
    }

    public Map<String, WebSocketSession> getRoomSessionMap(String roomCode) {
        return roomSessions.getOrDefault(roomCode, new ConcurrentHashMap<>());
    }

    public Set<String> getActiveRoomCodes() {
        return roomSessions.keySet();
    }

    public Set<UUID> getUserIdsInRoom(String roomCode) {
        ConcurrentHashMap<String, WebSocketSession> sessions = roomSessions.get(roomCode);
        if (sessions == null) return Set.of();
        return sessions.keySet().stream()
                .map(sessionUserMap::get)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
    }
}
