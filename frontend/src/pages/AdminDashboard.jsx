import { useEffect, useState } from 'react';
import api from '../api/axios';
import { Link } from 'react-router';

function AdminDashboard() {

    const [complaints, setComplaints] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [staffName, setStaffName] = useState('');
    const [staffEmail, setStaffEmail] = useState('');
    const [staffPassword, setStaffPassword] = useState('');
    const [creatingStaff, setCreatingStaff] = useState(false);
    const [staffMembers, setStaffMembers] = useState([]);
    const [staffLoading, setStaffLoading] = useState(true);
    const [selectedStaff, setSelectedStaff] = useState({});
    const [assigning, setAssigning] = useState(false);
    const [reassigning, setReassigning] = useState(false);
    const [closingComplaintId, setClosingComplaintId] = useState(null);
    const [recommendations, setRecommendations] = useState({});
    const [recommendationLoading, setRecommendationLoading] = useState({});
    const [approvingComplaintId, setApprovingComplaintId] = useState(null);


    useEffect(() => {
        fetchComplaints();
        fetchStaffMembers();
    }, []);

    const fetchComplaints = async () => {
        try {
            const response = await api.get('/api/complaints');
            setComplaints(response.data);
        } catch (err) {
            console.log('Admin Dashboard Error:', err);
            setError('Unable to load complaint statistics.');
        } finally {
            setLoading(false);
        }
    };

    const createStaff = async (e) => {
        e.preventDefault();

        try {
            setCreatingStaff(true);

            const response = await api.post('/api/admin/staff', {
                name: staffName,
                email: staffEmail,
                password: staffPassword
            });

            alert(`Staff account created successfully! ID: ${response.data.id}`);

            setStaffName('');
            setStaffEmail('');
            setStaffPassword('');

        } catch (err) {
            console.log('Create Staff Error:', err.response?.data);

            alert(
                err.response?.data?.message ||
                err.response?.data?.error ||
                'Unable to create staff account.'
            );

        } finally {
            setCreatingStaff(false);
        }
    };
    const fetchStaffMembers = async () => {
        try {
            const response = await api.get('/api/admin/staff');
            setStaffMembers(response.data);
        } catch (err) {
            console.log('Fetch Staff Error:', err);
        } finally {
            setStaffLoading(false);
        }
    };

    const fetchRecommendation = async (complaintId) => {
        try {
            setRecommendationLoading((previous) => ({
                ...previous,
                [complaintId]: true
            }));

            const response = await api.get(
                `/api/assignments/${complaintId}/recommendation`
            );

            setRecommendations((previous) => ({
                ...previous,
                [complaintId]: response.data
            }));

        } catch (err) {
            console.log('Recommendation Error:', err.response?.data);

            alert(
                err.response?.data?.message ||
                'Unable to fetch staff recommendation.'
            );

        } finally {
            setRecommendationLoading((previous) => ({
                ...previous,
                [complaintId]: false
            }));
        }
    };
    const assignComplaint = async (complaintId) => {
        const staffId = selectedStaff[complaintId];

        if (!staffId) {
            alert('Please select a staff member first.');
            return;
        }

        try {
            setAssigning(true);

            await api.post(`/api/assignments/${complaintId}`, {
                assignedToUserId: Number(staffId),
                remarks: 'Assigned by Admin through dashboard'
            });

            alert('Complaint assigned successfully!');

            fetchComplaints();

        } catch (err) {
            console.log('Assignment Error:', err.response?.data);

            alert(
                err.response?.data?.message ||
                err.response?.data?.error ||
                'Unable to assign complaint.'
            );

        } finally {
            setAssigning(false);
        }
    };
    const approveRecommendation = async (complaintId) => {
        const recommendation = recommendations[complaintId];

        if (!recommendation?.recommendedStaffId) {
            alert('No valid staff recommendation found.');
            return;
        }

        try {
            setApprovingComplaintId(complaintId);

            await api.post(`/api/assignments/${complaintId}`, {
                assignedToUserId: Number(recommendation.recommendedStaffId),
                remarks: 'Smart staff recommendation approved by Admin'
            });

            alert('Recommended staff assigned successfully!');

            setRecommendations((previous) => ({
                ...previous,
                [complaintId]: null
            }));

            await fetchComplaints();

        } catch (err) {
            alert(
                err.response?.data?.message ||
                'Unable to approve staff recommendation.'
            );
        } finally {
            setApprovingComplaintId(null);
        }
    };
    const reassignComplaint = async (complaintId) => {
        const staffId = selectedStaff[complaintId];

        if (!staffId) {
            alert('Please select a staff member first.');
            return;
        }

        try {
            setReassigning(true);

            await api.put(`/api/assignments/${complaintId}/reassign`, {
                assignedToUserId: Number(staffId),
                remarks: 'Reassigned by Admin through dashboard'
            });

            alert('Complaint reassigned successfully!');

            fetchComplaints();

        } catch (err) {
            console.log('Reassignment Error:', err.response?.data);

            alert(
                err.response?.data?.message ||
                err.response?.data?.error ||
                'Unable to reassign complaint.'
            );

        } finally {
            setReassigning(false);
        }
    };
    const closeComplaint = async (complaintId) => {

        const confirmed = window.confirm(
            'Are you sure you want to close this complaint?'
        );

        if (!confirmed) {
            return;
        }

        try {
            setClosingComplaintId(complaintId);

            await api.put(`/api/complaints/${complaintId}/status`, {
                status: 'CLOSED',
                remarks: 'Complaint reviewed and closed by Admin'
            });

            alert('Complaint closed successfully!');

            fetchComplaints();

        } catch (err) {
            console.log('Close Complaint Error:', err.response?.data);

            alert(
                err.response?.data?.message ||
                err.response?.data?.error ||
                'Unable to close complaint.'
            );

        } finally {
            setClosingComplaintId(null);
        }
    };

    const totalComplaints = complaints.length;

    const submitted = complaints.filter(
        (complaint) => complaint.status === 'SUBMITTED'
    ).length;

    const inProgress = complaints.filter(
        (complaint) => complaint.status === 'IN_PROGRESS'
    ).length;

    const resolved = complaints.filter(
        (complaint) => complaint.status === 'RESOLVED'
    ).length;

    if (loading) {
        return <p className="p-8">Loading dashboard...</p>;
    }

    if (error) {
        return <p className="p-8 text-red-600">{error}</p>;
    }

    return (
        <div className="min-h-screen bg-gray-100 p-8">

            <h1 className="text-3xl font-bold text-gray-800">
                Admin Dashboard
            </h1>

            <p className="mt-2 text-gray-600">
                Welcome to your CampusConnect Admin Portal.
            </p>
            <div className="mt-5">
                <Link
                    to="/admin/notifications"
                    className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 font-semibold text-white hover:bg-blue-700"
                >
                    🔔 Notifications
                </Link>
            </div>

            <h2 className="mt-8 mb-5 text-xl font-semibold">
                Complaint Overview
            </h2>

            <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">

                <div className="rounded-xl bg-white p-6 shadow-sm">
                    <p className="text-gray-500">Total Complaints</p>
                    <h3 className="mt-2 text-3xl font-bold text-blue-600">
                        {totalComplaints}
                    </h3>
                </div>

                <div className="rounded-xl bg-white p-6 shadow-sm">
                    <p className="text-gray-500">Submitted</p>
                    <h3 className="mt-2 text-3xl font-bold text-orange-500">
                        {submitted}
                    </h3>
                </div>

                <div className="rounded-xl bg-white p-6 shadow-sm">
                    <p className="text-gray-500">In Progress</p>
                    <h3 className="mt-2 text-3xl font-bold text-blue-600">
                        {inProgress}
                    </h3>
                </div>

                <div className="rounded-xl bg-white p-6 shadow-sm">
                    <p className="text-gray-500">Resolved</p>
                    <h3 className="mt-2 text-3xl font-bold text-green-600">
                        {resolved}
                    </h3>
                </div>

            </div>
            <div className="mt-10 rounded-xl bg-white p-6 shadow-sm">

                <h2 className="text-xl font-bold text-gray-800">
                    Create Staff Account
                </h2>

                <p className="mt-1 text-sm text-gray-500">
                    Add a new staff member to CampusConnect.
                </p>

                <form onSubmit={createStaff} className="mt-6 grid gap-4 sm:grid-cols-2">

                    <div>
                        <label className="mb-2 block font-medium text-gray-700">
                            Staff Name
                        </label>
                        <input
                            type="text"
                            value={staffName}
                            onChange={(e) => setStaffName(e.target.value)}
                            placeholder="Enter staff name"
                            required
                            className="w-full rounded-lg border border-gray-300 p-3 outline-none focus:border-blue-500"
                        />
                    </div>

                    <div>
                        <label className="mb-2 block font-medium text-gray-700">
                            Email Address
                        </label>
                        <input
                            type="email"
                            value={staffEmail}
                            onChange={(e) => setStaffEmail(e.target.value)}
                            placeholder="Enter email address"
                            required
                            className="w-full rounded-lg border border-gray-300 p-3 outline-none focus:border-blue-500"
                        />
                    </div>

                    <div>
                        <label className="mb-2 block font-medium text-gray-700">
                            Password
                        </label>
                        <input
                            type="password"
                            value={staffPassword}
                            onChange={(e) => setStaffPassword(e.target.value)}
                            placeholder="Create password"
                            required
                            minLength={8}
                            className="w-full rounded-lg border border-gray-300 p-3 outline-none focus:border-blue-500"
                        />
                    </div>

                    <div className="flex items-end">
                        <button
                            type="submit"
                            disabled={creatingStaff}
                            className="w-full rounded-lg bg-blue-600 px-5 py-3 font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
                        >
                            {creatingStaff ? 'Creating...' : 'Create Staff Account'}
                        </button>
                    </div>

                </form>
            </div>
            {/* Staff Management */}
            <div className="mt-10 bg-white p-6 rounded-lg shadow">
                <h2 className="text-2xl font-bold text-gray-800 mb-4">
                    Staff Management
                </h2>

                {staffLoading ? (
                    <p>Loading staff members...</p>
                ) : staffMembers.length === 0 ? (
                    <p className="text-gray-500">No staff members found.</p>
                ) : (
                    <table className="w-full border-collapse">
                        <thead>
                            <tr className="bg-gray-100 text-left">
                                <th className="p-3 border">ID</th>
                                <th className="p-3 border">Name</th>
                                <th className="p-3 border">Email</th>
                                <th className="p-3 border">Role</th>
                            </tr>
                        </thead>

                        <tbody>
                            {staffMembers.map((staff) => (
                                <tr key={staff.id}>
                                    <td className="p-3 border">{staff.id}</td>
                                    <td className="p-3 border">{staff.name}</td>
                                    <td className="p-3 border">{staff.email}</td>
                                    <td className="p-3 border">{staff.role}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>

            {/* Complaint Assignment */}
            <div className="mt-10 rounded-xl bg-white p-6 shadow-sm">

                <h2 className="text-2xl font-bold text-gray-800 mb-5">
                    Complaint Assignment
                </h2>

                <div className="space-y-4">

                    {complaints.length === 0 ? (
                        <p className="text-gray-500">No complaints available.</p>
                    ) : (

                        complaints.map((complaint) => (

                            <div
                                key={complaint.id}
                                className="border border-gray-200 rounded-lg p-5"
                            >

                                <div className="flex flex-col gap-3 sm:flex-row sm:justify-between">

                                    <div>
                                        <h3 className="font-semibold text-lg">
                                            {complaint.title}
                                        </h3>

                                        <p className="text-sm text-gray-500">
                                            Complaint ID: {complaint.id}
                                        </p>

                                        <p className="mt-1 text-sm">
                                            Status: {complaint.status}
                                        </p>
                                        {complaint.aiSummary && (
                                            <div className="mt-3 rounded-lg bg-purple-50 border border-purple-200 p-3">
                                                <p className="text-sm font-semibold text-purple-800">
                                                    AI Complaint Summary
                                                </p>

                                                <p className="mt-1 text-sm text-gray-700">
                                                    {complaint.aiSummary}
                                                </p>
                                            </div>
                                        )}
                                    </div>


                                    <div className="flex flex-col gap-3 sm:w-64">

                                        {['SUBMITTED', 'ASSIGNED'].includes(complaint.status) && (
                                            <>
                                                <select
                                                    value={selectedStaff[complaint.id] || ''}
                                                    onChange={(e) =>
                                                        setSelectedStaff((previous) => ({
                                                            ...previous,
                                                            [complaint.id]: e.target.value
                                                        }))
                                                    }
                                                    className="w-full rounded-lg border border-gray-300 p-2"
                                                >
                                                    <option value="">Select Staff Member</option>

                                                    {staffMembers.map((staff) => (
                                                        <option key={staff.id} value={staff.id}>
                                                            {staff.name}
                                                        </option>
                                                    ))}
                                                </select>

                                                {complaint.status === 'SUBMITTED' ? (
                                                    <>
                                                        <button
                                                            onClick={() => fetchRecommendation(complaint.id)}
                                                            disabled={recommendationLoading[complaint.id]}
                                                            className="rounded-lg bg-purple-600 px-4 py-2 text-white hover:bg-purple-700 disabled:opacity-50"
                                                        >
                                                            {recommendationLoading[complaint.id]
                                                                ? 'Finding Staff...'
                                                                : 'Get Staff Recommendation'}
                                                        </button>
                                                        <button
                                                            onClick={() => assignComplaint(complaint.id)}
                                                            disabled={assigning || reassigning}
                                                            className="rounded-lg bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
                                                        >
                                                            {assigning ? 'Assigning...' : 'Assign Complaint'}
                                                        </button>
                                                    </>
                                                ) : (
                                                    <button
                                                        onClick={() => reassignComplaint(complaint.id)}
                                                        disabled={assigning || reassigning}
                                                        className="rounded-lg bg-orange-600 px-4 py-2 text-white hover:bg-orange-700 disabled:opacity-50"
                                                    >
                                                        {reassigning ? 'Reassigning...' : 'Reassign Complaint'}
                                                    </button>
                                                )}
                                            </>
                                        )}

                                        {recommendations[complaint.id] && (
                                            <div className="rounded-lg border border-purple-200 bg-purple-50 p-3">
                                                <p className="font-semibold text-purple-800">
                                                    Staff Recommendation
                                                </p>

                                                {recommendations[complaint.id].recommendedStaffId ? (
                                                    <>
                                                        <p className="text-sm text-gray-700">
                                                            Recommended: {recommendations[complaint.id].recommendedStaffName}
                                                        </p>

                                                        <p className="text-sm text-gray-700">
                                                            Weighted workload: {recommendations[complaint.id].workload}
                                                        </p>

                                                        <p className="mt-1 text-sm text-gray-600">
                                                            {recommendations[complaint.id].reason}
                                                        </p>
                                                    </>
                                                ) : (
                                                    <p className="text-sm text-gray-600">
                                                        {recommendations[complaint.id].reason}
                                                    </p>
                                                )}

                                                {recommendations[complaint.id]?.recommendedStaffId && (
                                                    <button
                                                        onClick={() => approveRecommendation(complaint.id)}
                                                        disabled={approvingComplaintId === complaint.id}
                                                        className="rounded-lg bg-green-600 px-4 py-2 text-white hover:bg-green-700 disabled:opacity-50"
                                                    >
                                                        {approvingComplaintId === complaint.id
                                                            ? 'Approving...'
                                                            : 'Approve Recommendation'}
                                                    </button>
                                                )}
                                            </div>
                                        )}

                                        {complaint.status === 'RESOLVED' && (
                                            <button
                                                onClick={() => closeComplaint(complaint.id)}
                                                disabled={closingComplaintId === complaint.id}
                                                className="rounded-lg bg-green-600 px-4 py-2 text-white hover:bg-green-700 disabled:opacity-50"
                                            >
                                                {closingComplaintId === complaint.id
                                                    ? 'Closing...'
                                                    : 'Close Complaint'}
                                            </button>
                                        )}

                                        {complaint.status === 'CLOSED' && (
                                            <span className="rounded-lg bg-slate-200 px-4 py-2 text-slate-700 text-center">
                                                Closed
                                            </span>
                                        )}

                                    </div>


                                </div>

                            </div>

                        ))

                    )}

                </div>

            </div>

        </div>
    );
}

export default AdminDashboard;