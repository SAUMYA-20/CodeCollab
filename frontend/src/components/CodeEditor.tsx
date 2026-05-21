import Editor, { OnMount } from '@monaco-editor/react';
import { useRef } from 'react';

interface Props {
  value: string;
  language: string;
  onChange: (value: string) => void;
  onCursorChange?: (line: number, column: number) => void;
  readOnly?: boolean;
}

const LANG_MAP: Record<string, string> = {
  JAVA: 'java',
  PYTHON: 'python',
  CPP: 'cpp',
};

export default function CodeEditor({ value, language, onChange, onCursorChange, readOnly }: Props) {
  const debounceRef = useRef<ReturnType<typeof setTimeout>>();

  const handleMount: OnMount = (editor) => {
    editor.onDidChangeCursorPosition((e) => {
      onCursorChange?.(e.position.lineNumber, e.position.column);
    });
  };

  const handleChange = (v: string | undefined) => {
    const code = v ?? '';
    clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => onChange(code), 300);
  };

  return (
    <Editor
      height="100%"
      language={LANG_MAP[language] || 'java'}
      value={value}
      onChange={handleChange}
      onMount={handleMount}
      theme="vs-dark"
      options={{
        minimap: { enabled: false },
        fontSize: 14,
        fontFamily: 'JetBrains Mono',
        readOnly,
        scrollBeyondLastLine: false,
        automaticLayout: true,
        padding: { top: 16 },
      }}
    />
  );
}
