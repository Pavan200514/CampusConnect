import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { Link } from 'react-router';
import api from '../api/axios';

function StudentDashboard() {
    const { user, logout } = useAuth();
    const [complaints, setComplaints] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchComplaints = async () => {
            try {
                const response = await api.get('/api/complaints/my');
                setComplaints(response.data);
            } catch (error) {
                console.error('Failed to fetch complaints:', error);
            } finally {
                setLoading(false);
            }
        };

        fetchComplaints();
    }, []);
    const totalComplaints = complaints.length;

    const inProgressComplaints = complaints.filter(
        complaint => complaint.status === 'IN_PROGRESS'
    ).length;

    const resolvedComplaints = complaints.filter(
        complaint => complaint.status === 'RESOLVED'
    ).length;

    return (
        <div className="min-h-screen bg-slate-100 flex">

            {/* Sidebar */}
            <aside className="w-64 bg-slate-900 text-white hidden md:flex flex-col">
                <div className="px-6 py-7 border-b border-slate-700">
                    <h1 className="text-2xl font-bold">
                        Campus<span className="text-blue-400">Connect</span>
                    </h1>
                    <p className="text-xs text-slate-400 mt-2">
                        Student Portal
                    </p>
                </div>

                <nav className="flex-1 px-4 py-6 space-y-2">
                    <div className="bg-blue-600 text-white px-4 py-3 rounded-lg font-medium">
                        <span className="mr-3">▦</span>
                        Overview
                    </div>

                    <Link
                        to="/student/my-complaints"
                        className="block text-slate-300 px-4 py-3 rounded-lg hover:bg-slate-800 hover:text-white"
                    >
                        <span className="mr-3">▤</span>
                        My Complaints
                    </Link>

                    <Link
                        to="/student/submit-complaint"
                        className="block text-slate-300 px-4 py-3 rounded-lg hover:bg-slate-800 hover:text-white"
                    >
                        <span className="mr-3">＋</span>
                        Submit Complaint
                    </Link>

                    <Link
                        to="/student/notifications"
                        className="block text-slate-300 px-4 py-3 rounded-lg hover:bg-slate-800 hover:text-white"
                    >
                        <span className="mr-3">🔔</span>
                        Notifications
                    </Link>
                    <Link
                        to="/student/knowledge-assistant"
                        className="block text-slate-300 px-4 py-3 rounded-lg hover:bg-slate-800 hover:text-white"
                    >
                        <span className="mr-3">🤖</span>
                        Knowledge Assistant
                    </Link>
                </nav>

                <div className="p-4 border-t border-slate-700">
                    <p className="text-sm text-slate-400">Logged in as</p>
                    <p className="font-medium truncate mt-1">
                        {user?.name}
                    </p>
                    <button
                        onClick={logout}
                        className="mt-4 w-full text-left px-4 py-2 rounded-lg text-red-300 hover:bg-slate-800"
                    >
                        ↪ Logout
                    </button>
                </div>
            </aside>

            {/* Main content */}
            <main className="flex-1 min-w-0">

                {/* Header */}
                <header className="bg-white border-b border-slate-200 px-5 md:px-8 py-5 flex justify-between items-center">
                    <div>
                        <p className="text-sm text-slate-500">Student Portal</p>
                        <h2 className="text-xl font-semibold text-slate-800">
                            Dashboard
                        </h2>
                    </div>

                    <div className="flex items-center gap-3">
                        <div className="w-10 h-10 rounded-full bg-blue-100 text-blue-700 flex items-center justify-center font-bold">
                            {user?.name?.charAt(0)?.toUpperCase()}
                        </div>
                        <div className="hidden sm:block">
                            <p className="text-sm font-semibold text-slate-800">
                                {user?.name}
                            </p>
                            <p className="text-xs text-slate-500">
                                {user?.role}
                            </p>
                        </div>
                    </div>
                </header>

                {/* Dashboard body */}
                <div className="p-5 md:p-8 max-w-7xl mx-auto">

                    {/* Welcome banner */}
                    <section className="bg-gradient-to-r from-blue-700 to-indigo-600 rounded-2xl p-7 md:p-9 text-white shadow-lg">
                        <p className="text-blue-100 text-sm font-medium">
                            YOUR CAMPUS, YOUR VOICE
                        </p>

                        <h1 className="text-2xl md:text-3xl font-bold mt-3">
                            Welcome back, {user?.name}!
                        </h1>

                        <p className="text-blue-100 mt-3 max-w-xl leading-relaxed">
                            Stay updated on your complaints, track their progress,
                            and communicate with your campus administration.
                        </p>

                        <div className="mt-6 inline-flex items-center gap-2 bg-white/15 px-4 py-2 rounded-lg text-sm">
                            <span>✓</span>
                            Student account active
                        </div>
                    </section>

                    {/* Overview cards */}
                    <section className="mt-8">
                        <h2 className="text-lg font-bold text-slate-800">
                            Complaint Overview
                        </h2>
                        <p className="text-sm text-slate-500 mt-1">
                            A quick look at your complaint activity.
                        </p>

                        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5 mt-5">

                            <div className="bg-white rounded-xl p-6 border border-slate-200 shadow-sm">
                                <div className="w-11 h-11 rounded-lg bg-blue-100 text-blue-700 flex items-center justify-center text-xl">
                                    ▤
                                </div>
                                <p className="text-sm text-slate-500 mt-5">
                                    Total Complaints
                                </p>
                                <p className="text-3xl font-bold text-slate-800 mt-1">
                                    {loading ? '...' : totalComplaints}
                                </p>
                                <p className="text-xs text-slate-400 mt-2">
                                    Your submitted complaints
                                </p>
                            </div>

                            <div className="bg-white rounded-xl p-6 border border-slate-200 shadow-sm">
                                <div className="w-11 h-11 rounded-lg bg-amber-100 text-amber-700 flex items-center justify-center text-xl">
                                    ◷
                                </div>
                                <p className="text-sm text-slate-500 mt-5">
                                    In Progress
                                </p>
                                <p className="text-3xl font-bold text-slate-800 mt-1">{loading ? '...' : inProgressComplaints}</p>
                                <p className="text-xs text-slate-400 mt-2">
                                    Complaints being handled
                                </p>
                            </div>

                            <div className="bg-white rounded-xl p-6 border border-slate-200 shadow-sm">
                                <div className="w-11 h-11 rounded-lg bg-emerald-100 text-emerald-700 flex items-center justify-center text-xl">
                                    ✓
                                </div>
                                <p className="text-sm text-slate-500 mt-5">
                                    Resolved
                                </p>
                                <p className="text-3xl font-bold text-slate-800 mt-1">{loading ? '...' : resolvedComplaints}</p>
                                <p className="text-xs text-slate-400 mt-2">
                                    Successfully resolved complaints
                                </p>
                            </div>

                        </div>
                    </section>

                    {/* Getting started */}
                    <section className="mt-8 bg-white border border-slate-200 rounded-xl p-6 md:p-7 shadow-sm">
                        <h2 className="text-lg font-bold text-slate-800">
                            How CampusConnect helps you
                        </h2>

                        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mt-6">

                            <Link
                                to="/student/submit-complaint"
                                className="block p-4 rounded-xl hover:bg-slate-50 transition cursor-pointer"
                            >
                                <p className="text-2xl">📝</p>
                                <h3 className="font-semibold text-slate-800 mt-3">
                                    Submit a complaint
                                </h3>
                                <p className="text-sm text-slate-500 mt-2 leading-relaxed">
                                    Report campus issues with details and supporting files.
                                </p>
                                <p className="text-sm text-blue-600 font-medium mt-3">
                                    Submit now →
                                </p>
                            </Link>

                            <Link
                                to="/student/my-complaints"
                                className="block p-4 rounded-xl hover:bg-slate-50 transition cursor-pointer"
                            >
                                <p className="text-2xl">🔍</p>
                                <h3 className="font-semibold text-slate-800 mt-3">
                                    Track progress
                                </h3>
                                <p className="text-sm text-slate-500 mt-2 leading-relaxed">
                                    Follow complaint assignments and status updates.
                                </p>
                                <p className="text-sm text-blue-600 font-medium mt-3">
                                    View complaints →
                                </p>
                            </Link>

                            <Link
                                to="/student/notifications"
                                className="block p-4 rounded-xl hover:bg-slate-50 transition cursor-pointer"
                            >
                                <p className="text-2xl">🔔</p>
                                <h3 className="font-semibold text-slate-800 mt-3">
                                    Get updates
                                </h3>
                                <p className="text-sm text-slate-500 mt-2 leading-relaxed">
                                    Stay informed when your complaint status changes.
                                </p>
                                <p className="text-sm text-blue-600 font-medium mt-3">
                                    View notifications →
                                </p>

                            </Link>

                            <Link
                                to="/student/knowledge-assistant"
                                className="block p-4 rounded-xl hover:bg-slate-50 transition cursor-pointer"
                            >
                                <p className="text-2xl">🤖</p>

                                <h3 className="font-semibold text-slate-800 mt-3">
                                    Ask the Knowledge Assistant
                                </h3>

                                <p className="text-sm text-slate-500 mt-2 leading-relaxed">
                                    Get answers about hostel facilities, transport and campus services.
                                </p>

                                <p className="text-sm text-blue-600 font-medium mt-3">
                                    Ask a question →
                                </p>
                            </Link>

                        </div>
                    </section>

                    <p className="text-center text-xs text-slate-400 mt-8">
                        CampusConnect · Student Portal
                    </p>

                </div>
            </main>
        </div>
    );
}

export default StudentDashboard;
