
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router';
import ComplaintAttachments from '../components/ComplaintAttachments';
import api from '../api/axios';

function ComplaintDetails() {
  const { id } = useParams();

  const [complaint, setComplaint] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchDetails = async () => {
      try {
        const [complaintResponse, historyResponse] = await Promise.all([
          api.get(`/api/complaints/my`),
          api.get(`/api/complaints/${id}/history`),
        ]);

        const selectedComplaint = complaintResponse.data.find(
          (item) => String(item.id) === String(id)
        );

        if (!selectedComplaint) {
          setError('Complaint not found.');
          return;
        }

        setComplaint(selectedComplaint);
        setHistory(historyResponse.data);
      } catch (err) {
        setError(
          err.response?.data?.message ||
          'Unable to load complaint details.'
        );
      } finally {
        setLoading(false);
      }
    };

    fetchDetails();
  }, [id]);

  if (loading) {
    return <p className="text-center py-16 text-slate-500">Loading complaint details...</p>;
  }

  if (error) {
    return (
      <div className="min-h-screen bg-slate-100 p-8">
        <p className="text-red-600">{error}</p>
        <Link to="/student/my-complaints" className="text-blue-600 underline">
          Back to My Complaints
        </Link>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-100 p-5 md:p-10">
      <div className="max-w-4xl mx-auto">
        <Link
          to="/student/my-complaints"
          className="text-blue-600 hover:underline text-sm"
        >
          ← Back to My Complaints
        </Link>

        <div className="mt-5 bg-white rounded-xl border border-slate-200 shadow-sm p-6">
          <p className="text-sm text-slate-500">Complaint #{complaint.id}</p>

          <h1 className="text-2xl font-bold text-slate-800 mt-2">
            {complaint.title}
          </h1>

          <p className="text-slate-600 mt-4 whitespace-pre-wrap">
            {complaint.description}
          </p>

          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-8">
            <div>
              <p className="text-xs text-slate-500">Category</p>
              <p className="font-semibold mt-1">{complaint.category}</p>
            </div>

            <div>
              <p className="text-xs text-slate-500">Priority</p>
              <p className="font-semibold mt-1">{complaint.priority}</p>
            </div>

            <div>
              <p className="text-xs text-slate-500">Status</p>
              <p className="font-semibold mt-1">{complaint.status}</p>
            </div>

            <div>
              <p className="text-xs text-slate-500">Submitted</p>
              <p className="font-semibold mt-1">
                {complaint.createdAt
                  ? new Date(complaint.createdAt).toLocaleDateString()
                  : '—'}
              </p>
            </div>
          </div>
        </div>

        <ComplaintAttachments complaintId={complaint.id} />

        <div className="mt-7 bg-white rounded-xl border border-slate-200 shadow-sm p-6">
          <h2 className="text-xl font-bold text-slate-800">
            Status History
          </h2>

          {history.length === 0 ? (
            <p className="text-slate-500 mt-5">
              No status history available yet.
            </p>
          ) : (
            <div className="mt-6 space-y-5">
              {history.map((item, index) => (
                <div key={item.id ?? index} className="flex gap-4">
                  <div className="w-3 h-3 mt-1.5 rounded-full bg-blue-600 shrink-0" />

                  <div>
                    <p className="font-semibold text-slate-800">
                      {item.status}
                    </p>

                    {item.remark && (
                      <p className="text-sm text-slate-600 mt-1">
                        {item.remark}
                      </p>
                    )}

                    <p className="text-xs text-slate-400 mt-1">
                      {item.changedAt
                        ? new Date(item.changedAt).toLocaleString()
                        : ''}
                    </p>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default ComplaintDetails;
