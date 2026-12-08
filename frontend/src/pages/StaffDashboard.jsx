
import { useEffect, useState } from 'react';
import api from '../api/axios';

function StaffDashboard() {

    const [complaints, setComplaints] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [statusByComplaint, setStatusByComplaint] = useState({});
    const [complaintDetailsById, setComplaintDetailsById] = useState({});
    const [updating, setUpdating] = useState(false);
    useEffect(() => {
        fetchAssignedComplaints();
    }, []);

    const fetchAssignedComplaints = async () => {
        try {
            const [assignmentResponse, complaintResponse] = await Promise.all([
                api.get('/api/assignments/my'),
                api.get('/api/complaints')
            ]);

            setComplaints(assignmentResponse.data);

            const statusMap = {};

            complaintResponse.data.forEach((complaint) => {
                statusMap[complaint.id] = complaint.status;
            });
            const detailsMap = {};

            complaintResponse.data.forEach((complaint) => {
                detailsMap[complaint.id] = complaint;
            });

            setComplaintDetailsById(detailsMap);

            setStatusByComplaint(statusMap);

        } catch (err) {
            console.log('Dashboard Error:', err);
            setError('Unable to load assigned complaints.');
        } finally {
            setLoading(false);
        }
    };

    const updateComplaintStatus = async (complaintId, status) => {
        try {
            setUpdating(true);

            await api.put(`/api/complaints/${complaintId}/status`, {
                status: status,
                remarks: status === 'IN_PROGRESS'
                    ? 'Staff started working on this complaint'
                    : 'Complaint has been resolved by staff'
            });

            setStatusByComplaint((previous) => ({
                ...previous,
                [complaintId]: status
            }));

            alert('Complaint status updated successfully!');

        } catch (err) {
            console.log('Status Update Error:', err);
            console.log('Backend Response:', err.response?.data);
            console.log('HTTP Status:', err.response?.status);

            alert(JSON.stringify(err.response?.data));

        } finally {
            setUpdating(false);
        }
    };

    if (loading) {
        return <p className="p-8">Loading complaints...</p>;
    }

    if (error) {
        return <p className="p-8 text-red-600">{error}</p>;
    }

    return (
        <div className="min-h-screen bg-gray-100 p-8">

            <h1 className="text-3xl font-bold text-gray-800">
                Staff Dashboard
            </h1>

            <p className="mt-2 text-gray-600">
                Welcome to your CampusConnect Staff Portal.
            </p>

            <h2 className="mt-8 mb-4 text-xl font-semibold">
                My Assigned Complaints
            </h2>

            {complaints.length === 0 ? (
                <p className="text-gray-600">
                    No complaints assigned to you yet.
                </p>
            ) : (

                <div className="grid gap-4">

                    {complaints.map((complaint) => (

                        <div
                            key={complaint.id}
                            className="rounded-lg bg-white p-5 shadow-sm"
                        >

                            <h3 className="text-lg font-semibold">
                                {complaint.complaintTitle}
                            </h3>

                            <p className="mt-2 text-gray-600">
                                Complaint ID: {complaint.complaintId}
                            </p>

                            <p className="mt-1 text-gray-600">
                                Assigned By: {complaint.assignedByName}
                            </p>

                            <p className="mt-1 text-gray-600">
                                Assigned At: {complaint.assignedAt}
                            </p>

                            <p className="mt-1 text-gray-600">
                                Remarks: {complaint.remarks || 'No remarks'}
                            </p>
                            {complaintDetailsById[complaint.complaintId]?.description && (
                                <div className="mt-3">
                                    <p className="font-semibold text-gray-800">
                                        Original Complaint:
                                    </p>
                                    <p className="mt-1 text-gray-600">
                                        {complaintDetailsById[complaint.complaintId].description}
                                    </p>
                                </div>
                            )}

                            {complaintDetailsById[complaint.complaintId]?.aiSummary && (
                                <div className="mt-3 rounded-lg border border-purple-200 bg-purple-50 p-3">
                                    <p className="font-semibold text-purple-800">
                                        AI Complaint Summary
                                    </p>
                                    <p className="mt-1 text-sm text-gray-700">
                                        {complaintDetailsById[complaint.complaintId].aiSummary}
                                    </p>
                                </div>
                            )}
                            <p className="mt-3 font-semibold">
                                Status: {statusByComplaint[complaint.complaintId] || 'UNKNOWN'}
                            </p>

                            <div className="mt-4 flex gap-3">

                                {statusByComplaint[complaint.complaintId] === 'ASSIGNED' && (
                                    <button
                                        onClick={() =>
                                            updateComplaintStatus(complaint.complaintId, 'IN_PROGRESS')
                                        }
                                        disabled={updating}
                                        className="rounded-lg bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
                                    >
                                        Start Working
                                    </button>
                                )}

                                {statusByComplaint[complaint.complaintId] === 'IN_PROGRESS' && (
                                    <button
                                        onClick={() =>
                                            updateComplaintStatus(complaint.complaintId, 'RESOLVED')
                                        }
                                        disabled={updating}
                                        className="rounded-lg bg-green-600 px-4 py-2 text-white hover:bg-green-700 disabled:opacity-50"
                                    >
                                        Mark as Resolved
                                    </button>
                                )}

                                {statusByComplaint[complaint.complaintId] === 'RESOLVED' && (
                                    <span className="rounded-lg bg-green-100 px-4 py-2 font-semibold text-green-700">
                                        Resolved
                                    </span>
                                )}

                            </div>



                        </div>

                    ))}

                </div>

            )}

        </div>
    );
}

export default StaffDashboard;
