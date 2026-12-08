
import { useState } from 'react';
import { useNavigate, Link } from 'react-router';
import api from '../api/axios';

function SubmitComplaint() {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    title: '',
    description: '',
    category: '',
  });

  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [duplicates, setDuplicates] = useState([]);
  const [checkingDuplicates, setCheckingDuplicates] = useState(false);
  const [duplicateMessage, setDuplicateMessage] = useState('');
  const [duplicatesChecked, setDuplicatesChecked] = useState(false);

  const handleChange = (event) => {
    setFormData({
      ...formData,
      [event.target.name]: event.target.value,
    });

    setDuplicates([]);
    setDuplicateMessage('');
    setDuplicatesChecked(false);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');

    try {
      setLoading(true);

      await api.post('/api/complaints', formData);

      alert('Complaint submitted successfully!');
      navigate('/student/dashboard');

    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to submit complaint. Please try again.'
      );
    } finally {
      setLoading(false);
    }
  };

  const handleCheckDuplicates = async () => {
    setError('');
    setDuplicateMessage('');
    setDuplicates([]);
    setDuplicatesChecked(false);

    try {
      setCheckingDuplicates(true);

      const response = await api.post(
        '/api/complaints/duplicates/check',
        {
          title: formData.title,
          description: formData.description,
        }
      );

      setDuplicates(response.data.duplicates || []);
      setDuplicateMessage(response.data.message);
      setDuplicatesChecked(true);

    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to check for similar complaints.'
      );
    } finally {
      setCheckingDuplicates(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-100 p-5 md:p-10">

      <div className="max-w-3xl mx-auto">

        <Link
          to="/student/dashboard"
          className="text-blue-600 hover:underline text-sm font-medium"
        >
          ← Back to Dashboard
        </Link>

        <div className="bg-white rounded-2xl shadow-sm border border-slate-200 mt-5 overflow-hidden">

          <div className="bg-gradient-to-r from-blue-700 to-indigo-600 p-7 text-white">
            <p className="text-blue-100 text-sm font-medium">
              STUDENT SERVICES
            </p>

            <h1 className="text-2xl md:text-3xl font-bold mt-2">
              Submit a Complaint
            </h1>

            <p className="text-blue-100 mt-2 text-sm">
              Tell us about the issue. Our campus team will review it.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="p-6 md:p-8 space-y-6">

            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-2">
                Complaint Title
              </label>

              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleChange}
                maxLength={200}
                placeholder="e.g. Water leakage in hostel"
                required
                className="w-full border border-slate-300 rounded-lg p-3 outline-none focus:ring-2 focus:ring-blue-500"
              />

              <p className="text-xs text-slate-400 mt-1">
                Maximum 200 characters
              </p>
            </div>

            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-2">
                Category
              </label>

              <select
                name="category"
                value={formData.category}
                onChange={handleChange}
                required
                className="w-full border border-slate-300 rounded-lg p-3 bg-white outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option value="">Select a category</option>
                <option value="HOSTEL">Hostel</option>
                <option value="ACADEMIC">Academic</option>
                <option value="INFRASTRUCTURE">Infrastructure</option>
                <option value="TRANSPORT">Transport</option>
                <option value="OTHER">Other</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-2">
                Description
              </label>

              <textarea
                name="description"
                value={formData.description}
                onChange={handleChange}
                rows={6}
                placeholder="Describe the issue in detail..."
                required
                className="w-full border border-slate-300 rounded-lg p-3 outline-none focus:ring-2 focus:ring-blue-500 resize-y"
              />

            </div>

            <div>
              <button
                type="button"
                onClick={handleCheckDuplicates}
                disabled={
                  checkingDuplicates ||
                  !formData.title.trim() ||
                  !formData.description.trim()
                }
                className="w-full sm:w-auto bg-indigo-600 text-white px-5 py-3 rounded-lg font-semibold hover:bg-indigo-700 disabled:opacity-50"
              >
                {checkingDuplicates
                  ? 'Checking for similar complaints...'
                  : '🔍 Check for Duplicates'}
              </button>
            </div>

            {error && (
              <div className="bg-red-50 border border-red-200 text-red-700 p-3 rounded-lg text-sm">
                {error}
              </div>
            )}

            {duplicatesChecked && (
              <div className="bg-indigo-50 border border-indigo-200 rounded-lg p-5">

                <h3 className="font-bold text-indigo-900">
                  🔍 Duplicate Detection Results
                </h3>

                <p className="text-sm text-indigo-700 mt-2">
                  {duplicateMessage}
                </p>

                {duplicates.length > 0 ? (
                  <div className="mt-4 space-y-3">
                    {duplicates.map((duplicate) => (
                      <div
                        key={duplicate.complaint_id}
                        className="bg-white border border-indigo-100 rounded-lg p-4"
                      >
                        <p className="font-semibold text-slate-800">
                          {duplicate.title}
                        </p>

                        <p className="text-sm text-slate-500 mt-1">
                          Complaint #{duplicate.complaint_id}
                        </p>

                        <p className="text-sm font-semibold text-indigo-700 mt-2">
                          Similarity: {(duplicate.similarity * 100).toFixed(2)}%
                        </p>
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-sm text-green-700 mt-3">
                    No similar complaints found. You can proceed with submission.
                  </p>
                )}

              </div>
            )}

            <div className="flex flex-col sm:flex-row gap-3 pt-2">

              <button
                type="submit"
                disabled={loading}
                className="flex-1 bg-blue-600 text-white py-3 rounded-lg font-semibold hover:bg-blue-700 disabled:opacity-50"
              >
                {loading ? 'Submitting...' : 'Submit Complaint'}
              </button>

              <button
                type="button"
                onClick={() => navigate('/student/dashboard')}
                className="px-6 py-3 rounded-lg border border-slate-300 text-slate-700 hover:bg-slate-50"
              >
                Cancel
              </button>

            </div>

          </form>
        </div>

        <p className="text-center text-xs text-slate-400 mt-5">
          CampusConnect · Student Complaint Portal
        </p>

      </div>
    </div>
  );
}

export default SubmitComplaint;
