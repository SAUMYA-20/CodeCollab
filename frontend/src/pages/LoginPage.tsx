import { FormEvent, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, ApiResponse } from '../api/client';
import { useAuthStore } from '../store/authStore';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const setAuth = useAuthStore((s) => s.setAuth);
  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post<ApiResponse<{ accessToken: string; refreshToken: string; user: unknown }>>('/auth/login', { email, password });
      if (data.success) {
        setAuth(data.data.accessToken, data.data.refreshToken, data.data.user as Parameters<typeof setAuth>[2]);
        navigate('/');
      }
    } catch {
      setError('Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center px-4">
      <div className="card w-full max-w-md">
        <h1 className="text-2xl font-bold text-center mb-2">Welcome back</h1>
        <p className="text-slate-400 text-center text-sm mb-8">Sign in to CodeCollab</p>
        <form onSubmit={handleSubmit} className="space-y-4">
          <input className="input-field" type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <input className="input-field" type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          {error && <p className="text-red-400 text-sm">{error}</p>}
          <button type="submit" className="btn-primary w-full" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>
        <p className="text-center text-sm text-slate-400 mt-6">
          No account? <Link to="/register" className="text-brand-light hover:underline">Register</Link>
        </p>
        <p className="text-center text-xs text-slate-600 mt-4">Demo: demo@codecollab.dev / Demo@1234</p>
      </div>
    </div>
  );
}
