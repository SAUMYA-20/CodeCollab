import { useCallback, useEffect, useRef } from 'react';
import { useAuthStore } from '../store/authStore';

export type WsEventType =
  | 'ROOM_JOIN' | 'ROOM_LEAVE' | 'CODE_CHANGE' | 'CURSOR_MOVE'
  | 'RUN_CODE' | 'CONSOLE_OUTPUT' | 'SUBMISSION_RESULT' | 'USER_TYPING' | 'SYNC_STATE';

export interface WsMessage {
  type: WsEventType;
  roomCode: string;
  userId?: string;
  username?: string;
  payload?: Record<string, unknown>;
  timestamp?: number;
}

const WS_BASE = import.meta.env.VITE_WS_URL || `${window.location.protocol === 'https:' ? 'wss' : 'ws'}://${window.location.host}`;

export function useCollaborationSocket(
  roomCode: string,
  onMessage: (msg: WsMessage) => void
) {
  const wsRef = useRef<WebSocket | null>(null);
  const token = useAuthStore((s) => s.accessToken);

  const send = useCallback((msg: Partial<WsMessage>) => {
    if (wsRef.current?.readyState === WebSocket.OPEN) {
      wsRef.current.send(JSON.stringify({ ...msg, roomCode, timestamp: Date.now() }));
    }
  }, [roomCode]);

  useEffect(() => {
    if (!token || !roomCode) return;

    const url = `${WS_BASE}/ws/collaborate?token=${encodeURIComponent(token)}&roomCode=${encodeURIComponent(roomCode)}`;
    const ws = new WebSocket(url);
    wsRef.current = ws;

    ws.onmessage = (event) => {
      try {
        onMessage(JSON.parse(event.data));
      } catch { /* ignore */ }
    };

    return () => {
      ws.close();
      wsRef.current = null;
    };
  }, [roomCode, token, onMessage]);

  return { send };
}
