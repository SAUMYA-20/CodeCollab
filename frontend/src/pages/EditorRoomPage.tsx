import { useCallback, useEffect, useRef, useState } from 'react';
import { useParams } from 'react-router-dom';
import { api, ApiResponse } from '../api/client';
import CodeEditor from '../components/CodeEditor';
import ConsolePanel from '../components/ConsolePanel';
import ProblemPanel from '../components/ProblemPanel';
import { useCollaborationSocket, WsMessage } from '../hooks/useCollaborationSocket';
import { useAuthStore } from '../store/authStore';

interface RoomData {
  roomCode: string;
  name: string;
  language: string;
  sharedCode: string;
  problem?: { id: string; title: string; description: string; difficulty: string; constraints?: string; examples?: string; tags?: string[] };
  participants: { userId: string; username: string; displayName: string; host: boolean }[];
}

interface CursorPos { userId: string; username: string; line: number; column: number; color: string }

const CURSOR_COLORS = ['#f472b6', '#34d399', '#fbbf24', '#60a5fa', '#a78bfa'];

export default function EditorRoomPage() {
  const { code: roomCode } = useParams<{ code: string }>();
  const user = useAuthStore((s) => s.user);
  const [room, setRoom] = useState<RoomData | null>(null);
  const [editorCode, setEditorCode] = useState('');
  const [language, setLanguage] = useState('JAVA');
  const [consoleOut, setConsoleOut] = useState('');
  const [consoleErr, setConsoleErr] = useState('');
  const [stdin, setStdin] = useState('');
  const [cursors, setCursors] = useState<CursorPos[]>([]);
  const [participants, setParticipants] = useState<string[]>([]);
  const isRemoteChange = useRef(false);

  useEffect(() => {
    if (!roomCode) return;
    api.get<ApiResponse<RoomData>>(`/rooms/${roomCode}`)
      .then(({ data }) => {
        if (data.success) {
          setRoom(data.data);
          setEditorCode(data.data.sharedCode || '');
          setLanguage(data.data.language || 'JAVA');
        }
      });
  }, [roomCode]);

  const handleWsMessage = useCallback((msg: WsMessage) => {
    switch (msg.type) {
      case 'CODE_CHANGE':
        if (msg.userId !== user?.id && msg.payload?.code) {
          isRemoteChange.current = true;
          setEditorCode(msg.payload.code as string);
        }
        break;
      case 'CURSOR_MOVE':
        if (msg.userId && msg.username) {
          const idx = [...participants, msg.userId].indexOf(msg.userId);
          setCursors((prev) => {
            const filtered = prev.filter((c) => c.userId !== msg.userId);
            return [...filtered, {
              userId: msg.userId!,
              username: msg.username!,
              line: msg.payload?.line as number,
              column: msg.payload?.column as number,
              color: CURSOR_COLORS[idx % CURSOR_COLORS.length],
            }];
          });
        }
        break;
      case 'ROOM_JOIN':
        if (msg.payload?.username) setParticipants((p) => [...new Set([...p, msg.payload!.username as string])]);
        if (msg.payload?.sharedCode && msg.userId !== user?.id) setEditorCode(msg.payload.sharedCode as string);
        break;
      case 'ROOM_LEAVE':
        if (msg.username) setParticipants((p) => p.filter((n) => n !== msg.username));
        break;
      case 'CONSOLE_OUTPUT':
        setConsoleOut((msg.payload?.stdout as string) || '');
        setConsoleErr((msg.payload?.stderr as string) || '');
        break;
      case 'USER_TYPING':
        break;
    }
  }, [user?.id, participants]);

  const { send } = useCollaborationSocket(roomCode || '', handleWsMessage);

  const handleCodeChange = (code: string) => {
    setEditorCode(code);
    if (!isRemoteChange.current) {
      send({ type: 'CODE_CHANGE', payload: { code } });
    }
    isRemoteChange.current = false;
  };

  const handleCursorChange = (line: number, column: number) => {
    send({ type: 'CURSOR_MOVE', payload: { line, column } });
  };

  const runCode = () => {
    send({ type: 'RUN_CODE', payload: { code: editorCode, input: stdin, language } });
  };

  const submitCode = async () => {
    if (!room?.problem?.id) return;
    const { data } = await api.post<ApiResponse<{ id: string; verdict: string }>>('/submissions', {
      problemId: room.problem.id,
      code: editorCode,
      language,
    });
    if (data.success) {
      const poll = setInterval(async () => {
        const res = await api.get<ApiResponse<{ verdict: string; passedTests: number; totalTests: number }>>(`/submissions/${data.data.id}`);
        if (res.data.success && res.data.data.verdict !== 'PENDING' && res.data.data.verdict !== 'RUNNING') {
          clearInterval(poll);
          setConsoleOut(`Verdict: ${res.data.data.verdict} (${res.data.data.passedTests}/${res.data.data.totalTests})`);
        }
      }, 1500);
    }
  };

  if (!room) return <div className="p-10 text-slate-500">Loading room...</div>;

  return (
    <div className="h-[calc(100vh-65px)] flex flex-col">
      <div className="flex items-center justify-between px-4 py-2 border-b border-surface-border bg-surface-card">
        <div className="flex items-center gap-4">
          <span className="font-semibold">{room.name}</span>
          <span className="text-xs font-mono text-slate-500 bg-surface px-2 py-1 rounded">{room.roomCode}</span>
          <span className="text-xs text-slate-500">{participants.length || room.participants?.length} online</span>
        </div>
        <div className="flex items-center gap-2">
          <select className="input-field w-32 py-1.5 text-sm" value={language} onChange={(e) => setLanguage(e.target.value)}>
            <option value="JAVA">Java</option>
            <option value="PYTHON">Python</option>
            <option value="CPP">C++</option>
          </select>
          <button onClick={runCode} className="btn-secondary text-sm">Run</button>
          {room.problem && <button onClick={submitCode} className="btn-primary text-sm">Submit</button>}
        </div>
      </div>

      <div className="flex-1 grid grid-cols-12 min-h-0">
        <div className="col-span-3 border-r border-surface-border overflow-hidden">
          <ProblemPanel problem={room.problem || null} />
        </div>
        <div className="col-span-6 flex flex-col min-h-0 relative">
          <div className="flex-1 min-h-0">
            <CodeEditor value={editorCode} language={language} onChange={handleCodeChange} onCursorChange={handleCursorChange} />
          </div>
          <div className="absolute top-2 right-2 flex flex-col gap-1">
            {cursors.map((c) => (
              <span key={c.userId} className="text-xs px-2 py-0.5 rounded" style={{ backgroundColor: c.color + '33', color: c.color }}>
                {c.username} L{c.line}
              </span>
            ))}
          </div>
          <div className="h-48">
            <ConsolePanel output={consoleOut} error={consoleErr} input={stdin} onInputChange={setStdin} />
          </div>
        </div>
        <div className="col-span-3 border-l border-surface-border p-4 overflow-auto">
          <h3 className="text-sm font-medium text-slate-400 mb-3">Participants</h3>
          <ul className="space-y-2">
            {room.participants?.map((p) => (
              <li key={p.userId} className="flex items-center gap-2 text-sm">
                <span className="w-2 h-2 rounded-full bg-emerald-400" />
                {p.displayName} {p.host && <span className="text-xs text-brand">host</span>}
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
}
