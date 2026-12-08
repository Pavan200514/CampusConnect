
import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import api from '../api/axios';

function MyComplaints() {
    const [complaints, setComplaints] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        const fetchComplaints = async () => {
            try {
                const response = await api.get('/api/complaints/my');
                setComplaints(response.data);
            } catch (err) {
                setError(
                    err.response?.data?.message ||
                    'Unable to load your complaints.'
                );
            } finally {
                setLoading(false);
            }
        };

        fetchComplaints();
    }, []);

    const getStatusStyle = (status) => {
        switch (status) {
            case 'SUBMITTED':
                return 'bg-blue-100 text-blue-700';
            case 'ASSIGNED':
                return 'bg-purple-100 text-purple-700';
            case 'IN_PROGRESS':
                return 'bg-amber-100 text-amber-700';
            case 'RESOLVED':
                return 'bg-emerald-100 text-emerald-700';
            case 'CLOSED':
                return 'bg-slate-200 text-slate-700';
            default:
                return 'bg-gray-100 text-gray-700';
        }
    };

    const getPriorityStyle = (priority) => {
        switch (priority) {
            case 'HIGH':
                return 'text-red-600';
            case 'MEDIUM':
                return 'text-amber-600';
            case 'LOW':
                return 'text-emerald-600';
            default:
                return 'text-slate-600';
        }
    };

    return (
        <div className="min-h-screen bg-slate-100 p-5 md:p-10">

            <div className="max-w-6xl mx-auto">

                <Link
                    to="/student/dashboard"
                    className="text-blue-600 hover:underline text-sm font-medium"
                >
                    ← Back to Dashboard
                </Link>

                <div className="mt-5 mb-7">
                    <h1 className="text-3xl font-bold text-slate-800">
                        My Complaints
                    </h1>
                    <p className="text-slate-500 mt-2">
                        Track and manage the complaints you have submitted.
                    </p>
                </div>

                {loading && (
                    <p className="text-slate-500 py-10 text-center">
                        Loading your complaints...
                    </p>
                )}

                {error && (
                    <div className="bg-red-50 text-red-700 p-4 rounded-lg">
                        {error}
                    </div>
                )}

                {!loading && !error && complaints.length === 0 && (
                    <div className="bg-white rounded-xl border border-slate-200 p-10 text-center">
                        <p className="text-4xl">📋</p>
                        <h2 className="text-xl font-semibold text-slate-800 mt-4">
                            No complaints yet
                        </h2>
                        <p className="text-slate-500 mt-2">
                            Your submitted complaints will appear here.
                        </p>
                        <Link
                            to="/student/submit-complaint"
                            className="inline-block mt-5 bg-blue-600 text-white px-5 py-3 rounded-lg hover:bg-blue-700"
                        >
                            Submit Your First Complaint
                        </Link>
                    </div>
                )}

                {!loading && !error && complaints.length > 0 && (
                    <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">

                        <div className="p-5 border-b border-slate-200 flex justify-between items-center">
                            <div>
                                <h2 className="font-semibold text-slate-800">
                                    Complaint History
                                </h2>
                                <p className="text-sm text-slate-500 mt-1">
                                    {complaints.length} complaint(s) submitted
                                </p>
                            </div>
                        </div>

                        <div className="overflow-x-auto">
                            <table className="w-full text-left">
                                <thead className="bg-slate-50 text-slate-500 text-xs uppercase">
                                    <tr>
                                        <th className="p-4">ID</th>
                                        <th className="p-4">Complaint</th>
                                        <th className="p-4">Category</th>
                                        <th className="p-4">Priority</th>
                                        <th className="p-4">Status</th>
                                        <th className="p-4">Created</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {complaints.map((complaint) => (
                                        <tr
                                            key={complaint.id}
                                            className="border-t border-slate-100 hover:bg-slate-50"
                                        >
                                            <td className="p-4 text-sm text-slate-500">
                                                #{complaint.id}
                                            </td>

                                            <td className="p-4">
                                                <Link
                                                    to={`/student/complaints/${complaint.id}`}
                                                    className="font-medium text-blue-600 hover:text-blue-800 hover:underline"
                                                >
                                                    {complaint.title}
                                                </Link>
                                            </td>

                                            <td className="p-4 text-sm text-slate-600">
                                                {complaint.category}
                                            </td>

                                            <td className={`p-4 text-sm font-semibold ${getPriorityStyle(complaint.priority)}`}>
                                                {complaint.priority}
                                            </td>

                                            <td className="p-4">
                                                <span className={`px-3 py-1 rounded-full text-xs font-semibold ${getStatusStyle(complaint.status)}`}>
                                                    {complaint.status?.replace('_', ' ')}
                                                </span>
                                            </td>

                                            <td className="p-4 text-sm text-slate-500">
                                                {complaint.createdAt
                                                    ? new Date(complaint.createdAt).toLocaleDateString()
                                                    : '—'}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                    </div>
                )}

            </div>
        </div>
    );
}

export default MyComplaints;
