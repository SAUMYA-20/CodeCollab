import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, ApiResponse } from '../api/client';

interface Problem {
  id: string;
  title: string;
  difficulty: string;
  tags: string[];
}

export default function DashboardPage() {
  const [problems, setProblems] = useState<Problem[]>([]);

  useEffect(() => {
    api.get<ApiResponse<{ content: Problem[] }>>('/problems', { params: { page: 0, size: 10 } })
      .then(({ data }) => { if (data.success) setProblems(data.data.content); })
      .catch(() => {});
  }, []);

  return (
    <div className="max-w-7xl mx-auto px-6 py-10">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold">Dashboard</h1>
          <p className="text-slate-400 mt-1">Practice problems or join a collaborative room</p>
        </div>
        <Link to="/lobby" className="btn-primary">Open Room Lobby</Link>
      </div>

      <section>
        <h2 className="text-lg font-semibold mb-4">Problems</h2>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {problems.map((p) => (
            <div key={p.id} className="card hover:border-brand/50 transition-colors">
              <div className="flex items-center justify-between mb-2">
                <h3 className="font-medium">{p.title}</h3>
                <span className="text-xs text-slate-500">{p.difficulty}</span>
              </div>
              <div className="flex flex-wrap gap-1">
                {p.tags?.map((t) => (
                  <span key={t} className="text-xs text-slate-500">{t}</span>
                ))}
              </div>
            </div>
          ))}
          {problems.length === 0 && (
            <p className="text-slate-500 col-span-full">No problems yet. Start backend with dev profile to seed data.</p>
          )}
        </div>
      </section>
    </div>
  );
}
