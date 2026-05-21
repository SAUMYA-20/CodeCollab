import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuthStore } from './store/authStore';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import RoomLobbyPage from './pages/RoomLobbyPage';
import EditorRoomPage from './pages/EditorRoomPage';
import SubmissionHistoryPage from './pages/SubmissionHistoryPage';
import Layout from './components/Layout';

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const token = useAuthStore((s) => s.accessToken);
  return token ? <>{children}</> : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route element={<Layout />}>
        <Route path="/" element={<PrivateRoute><DashboardPage /></PrivateRoute>} />
        <Route path="/lobby" element={<PrivateRoute><RoomLobbyPage /></PrivateRoute>} />
        <Route path="/room/:code" element={<PrivateRoute><EditorRoomPage /></PrivateRoute>} />
        <Route path="/submissions" element={<PrivateRoute><SubmissionHistoryPage /></PrivateRoute>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
