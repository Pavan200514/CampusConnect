
import { Routes, Route, Navigate, Link } from 'react-router';
import Register from './pages/Register';
import Login from './pages/Login';
import SubmitComplaint from './pages/SubmitComplaint';
import StudentDashboard from './pages/StudentDashboard';
import StaffDashboard from './pages/StaffDashboard';
import AdminDashboard from './pages/AdminDashboard';
import MyComplaints from './pages/MyComplaints';
import ComplaintDetails from './pages/ComplaintDetails';
import Notifications from './pages/Notifications';
import ProtectedRoute from './components/ProtectedRoute';
import { useAuth } from './context/AuthContext';
import KnowledgeAssistant from './pages/KnowledgeAssistant';

function Home() {
  const { user, logout } = useAuth();

  return (
    <div className="min-h-screen bg-gray-100 p-10">
      <h1 className="text-3xl font-bold text-blue-600">
        CampusConnect
      </h1>

      {user ? (
        <div className="mt-6">
          <p>Welcome, {user.name}</p>
          <p>Role: {user.role}</p>
          <button
            onClick={logout}
            className="mt-4 bg-red-600 text-white px-4 py-2 rounded"
          >
            Logout
          </button>
        </div>
      ) : (
        <div className="mt-6 flex gap-4">
          <Link to="/login" className="text-blue-600">Login</Link>
          <Link to="/register" className="text-blue-600">Register</Link>
        </div>
      )}
    </div>
  );
}

function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      <Route element={<ProtectedRoute allowedRoles={['STUDENT']} />}>
        <Route path="/student/dashboard" element={<StudentDashboard />} />
        <Route path="/student/submit-complaint" element={<SubmitComplaint />} />
        <Route path="/student/my-complaints" element={<MyComplaints />} />
        <Route path="/student/complaints/:id" element={<ComplaintDetails />} />
        <Route path="/student/notifications" element={<Notifications />} />
        <Route path="/student/knowledge-assistant" element={<KnowledgeAssistant />} />
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['STAFF']} />}>
        <Route path="/staff/dashboard" element={<StaffDashboard />} />
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
        <Route path="/admin/dashboard" element={<AdminDashboard />} />
        <Route path="/admin/notifications" element={<Notifications />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default App;
