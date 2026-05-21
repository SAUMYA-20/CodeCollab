interface Props {
  output: string;
  error: string;
  input: string;
  onInputChange: (v: string) => void;
}

export default function ConsolePanel({ output, error, input, onInputChange }: Props) {
  return (
    <div className="flex flex-col h-full border-t border-surface-border">
      <div className="px-4 py-2 text-xs font-medium text-slate-500 uppercase tracking-wider border-b border-surface-border">
        Console
      </div>
      <div className="flex-1 overflow-auto p-4 font-mono text-sm">
        {output && <pre className="text-emerald-400 whitespace-pre-wrap">{output}</pre>}
        {error && <pre className="text-red-400 whitespace-pre-wrap mt-2">{error}</pre>}
        {!output && !error && <span className="text-slate-600">Run code to see output...</span>}
      </div>
      <div className="border-t border-surface-border p-3">
        <label className="text-xs text-slate-500 mb-1 block">Input (stdin)</label>
        <textarea
          className="input-field font-mono text-sm h-20 resize-none"
          value={input}
          onChange={(e) => onInputChange(e.target.value)}
          placeholder="Custom input..."
        />
      </div>
    </div>
  );
}
