interface Problem {
  id: string;
  title: string;
  description: string;
  difficulty: string;
  constraints?: string;
  examples?: string;
  tags?: string[];
}

const DIFFICULTY_COLOR: Record<string, string> = {
  EASY: 'text-emerald-400 bg-emerald-400/10',
  MEDIUM: 'text-amber-400 bg-amber-400/10',
  HARD: 'text-red-400 bg-red-400/10',
};

export default function ProblemPanel({ problem }: { problem: Problem | null }) {
  if (!problem) {
    return (
      <div className="p-6 text-slate-500 text-sm">No problem assigned to this room.</div>
    );
  }

  return (
    <div className="h-full overflow-auto p-6 space-y-4">
      <div className="flex items-center gap-3">
        <h2 className="text-lg font-semibold text-white">{problem.title}</h2>
        <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${DIFFICULTY_COLOR[problem.difficulty] || ''}`}>
          {problem.difficulty}
        </span>
      </div>
      {problem.tags && (
        <div className="flex flex-wrap gap-2">
          {problem.tags.map((t) => (
            <span key={t} className="text-xs px-2 py-1 rounded bg-surface-border text-slate-400">{t}</span>
          ))}
        </div>
      )}
      <p className="text-sm text-slate-300 leading-relaxed whitespace-pre-wrap">{problem.description}</p>
      {problem.examples && (
        <div>
          <h3 className="text-sm font-medium text-slate-400 mb-2">Examples</h3>
          <pre className="text-sm bg-surface border border-surface-border rounded-lg p-4 font-mono text-slate-300 whitespace-pre-wrap">
            {problem.examples}
          </pre>
        </div>
      )}
      {problem.constraints && (
        <div>
          <h3 className="text-sm font-medium text-slate-400 mb-2">Constraints</h3>
          <p className="text-sm text-slate-400">{problem.constraints}</p>
        </div>
      )}
    </div>
  );
}
