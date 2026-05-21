import { useEffect, useState } from 'react';
import { api, ApiResponse } from '../api/client';

interface Submission {
  id: string;
  problemTitle: string;
  language: string;
  verdict: string;
  passedTests: number;
  totalTests: number;
  executionTimeMs: number;
  submittedAt: string;
}

const VERDICT_COLOR: Record<string, string> = {
  ACCEPTED: 'text-emerald-400',
  WRONG_ANSWER: 'text-red-400',
  TIME_LIMIT_EXCEEDED: 'text-amber-400',
  PENDING: 'text-slate-400',
  RUNNING: 'text-blue-400',
};

export default function SubmissionHistoryPage() {
  const [submissions, setSubmissions] = useState<Submission[]>([]);

  useEffect(() => {
    api.get<ApiResponse<{ content: Submission[] }>>('/submissions/history', { params: { page: 0, size: 50 } })
      .then(({ data }) => { if (data.success) setSubmissions(data.data.content); });
  }, []);

  return (
    <div className="max-w-5xl mx-auto px-6 py-10">
      <h1 className="text-3xl font-bold mb-8">Submission History</h1>
      <div className="space-y-3">
        {submissions.map((s) => (
          <div key={s.id} className="card flex items-center justify-between py-4">
            <div>
              <span className="font-medium">{s.problemTitle}</span>
              <span className="ml-3 text-xs text-slate-500">{s.language}</span>
            </div>
            <div className="flex items-center gap-6 text-sm">
              <span className={VERDICT_COLOR[s.verdict] || 'text-slate-400'}>{s.verdict}</span>
              <span className="text-slate-500">{s.passedTests}/{s.totalTests} tests</span>
              <span className="text-slate-600">{s.executionTimeMs}ms</span>
              <span className="text-slate-600 text-xs">{new Date(s.submittedAt).toLocaleString()}</span>
            </div>
          </div>
        ))}
        {submissions.length === 0 && <p className="text-slate-500">No submissions yet.</p>}
      </div>
    </div>
  );
}
