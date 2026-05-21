import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';

export default function Layout() {
  const { user, logout } = useAuthStore();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="min-h-screen flex flex-col">
      <header className="border-b border-surface-border bg-surface-card/50 backdrop-blur sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
          <Link to="/" className="text-xl font-bold text-brand-light">
            Code<span className="text-white">Collab</span>
          </Link>
          <nav className="flex items-center gap-6 text-sm text-slate-400">
            <Link to="/" className="hover:text-white transition-colors">Dashboard</Link>
            <Link to="/lobby" className="hover:text-white transition-colors">Rooms</Link>
            <Link to="/submissions" className="hover:text-white transition-colors">Submissions</Link>
          </nav>
          <div className="flex items-center gap-4">
            <span className="text-sm text-slate-400">{user?.displayName}</span>
            <button onClick={handleLogout} className="btn-secondary text-sm">Logout</button>
          </div>
        </div>
      </header>
      <main className="flex-1">
        <Outlet />
      </main>
    </div>
  );
}
