import { FormEvent, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, ApiResponse } from '../api/client';

interface Room {
  id: string;
  roomCode: string;
  name: string;
  status: string;
  participantCount: number;
}

export default function RoomLobbyPage() {
  const [rooms, setRooms] = useState<Room[]>([]);
  const [roomName, setRoomName] = useState('');
  const [joinCode, setJoinCode] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    api.get<ApiResponse<Room[]>>('/rooms/mine')
      .then(({ data }) => { if (data.success) setRooms(data.data); })
      .catch(() => {});
  }, []);

  const createRoom = async (e: FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const { data } = await api.post<ApiResponse<Room>>('/rooms', { name: roomName });
      if (data.success) navigate(`/room/${data.data.roomCode}`);
    } finally {
      setLoading(false);
    }
  };

  const joinRoom = async (e: FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const { data } = await api.post<ApiResponse<Room>>(`/rooms/${joinCode.toUpperCase()}/join`);
      if (data.success) navigate(`/room/${data.data.roomCode}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-6 py-10 space-y-8">
      <h1 className="text-3xl font-bold">Room Lobby</h1>

      <div className="grid md:grid-cols-2 gap-6">
        <form onSubmit={createRoom} className="card space-y-4">
          <h2 className="font-semibold">Create Room</h2>
          <input className="input-field" placeholder="Room name" value={roomName} onChange={(e) => setRoomName(e.target.value)} required />
          <button type="submit" className="btn-primary w-full" disabled={loading}>Create</button>
        </form>

        <form onSubmit={joinRoom} className="card space-y-4">
          <h2 className="font-semibold">Join Room</h2>
          <input className="input-field uppercase tracking-widest" placeholder="Room code" value={joinCode} onChange={(e) => setJoinCode(e.target.value)} maxLength={8} required />
          <button type="submit" className="btn-secondary w-full" disabled={loading}>Join</button>
        </form>
      </div>

      <section>
        <h2 className="font-semibold mb-4">Your Rooms</h2>
        <div className="space-y-2">
          {rooms.map((r) => (
            <div key={r.id} className="card flex items-center justify-between py-4">
              <div>
                <span className="font-medium">{r.name}</span>
                <span className="ml-3 text-xs text-slate-500 font-mono">{r.roomCode}</span>
              </div>
              <button className="btn-secondary text-sm" onClick={() => navigate(`/room/${r.roomCode}`)}>Enter</button>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
