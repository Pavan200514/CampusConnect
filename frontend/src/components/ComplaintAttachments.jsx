
import { useEffect, useState } from 'react';
import api from '../api/axios';

function ComplaintAttachments({ complaintId }) {
    const [attachments, setAttachments] = useState([]);
    const [selectedFile, setSelectedFile] = useState(null);
    const [loading, setLoading] = useState(true);
    const [uploading, setUploading] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    const fetchAttachments = async () => {
        try {
            const response = await api.get(
                `/api/attachments/complaint/${complaintId}`
            );
            setAttachments(response.data);
        } catch (err) {
            setError('Unable to load attachments.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchAttachments();
    }, [complaintId]);

    const handleUpload = async (event) => {
        event.preventDefault();

        if (!selectedFile) {
            setError('Please select a file first.');
            return;
        }

        const formData = new FormData();
        formData.append('file', selectedFile);

        try {
            setUploading(true);
            setError('');
            setMessage('');

            await api.post(
                `/api/attachments/complaint/${complaintId}`,
                formData,
                {
                    headers: {
                        'Content-Type': 'multipart/form-data',
                    },
                }
            );

            setSelectedFile(null);
            event.target.reset();

            setMessage('File uploaded successfully!');
            await fetchAttachments();
        } catch (err) {
            setError(
                err.response?.data?.message || 'File upload failed.'
            );
        } finally {
            setUploading(false);
        }
    };

    const handleDownload = async (attachment) => {
        try {
            const response = await api.get(
                `/api/attachments/${attachment.id}/download`,
                { responseType: 'blob' }
            );

            const url = window.URL.createObjectURL(
                new Blob([response.data])
            );

            const link = document.createElement('a');
            link.href = url;
            link.download = attachment.fileName;
            document.body.appendChild(link);
            link.click();
            link.remove();

            window.URL.revokeObjectURL(url);
        } catch (err) {
            setError('Unable to download this attachment.');
        }
    };

    const formatFileSize = (size) => {
        if (!size) return '0 KB';
        return `${(size / 1024).toFixed(1)} KB`;
    };

    return (
        <div className="mt-7 bg-white rounded-xl border border-slate-200 shadow-sm p-6">
            <h2 className="text-xl font-bold text-slate-800">
                Attachments
            </h2>

            <p className="text-sm text-slate-500 mt-1">
                Upload photos or PDF documents related to this complaint.
            </p>

            <form onSubmit={handleUpload} className="mt-5">
                <input
                    type="file"
                    accept=".pdf,.png,.jpg,.jpeg"
                    onChange={(event) => {
                        setSelectedFile(event.target.files[0] || null);
                        setError('');
                        setMessage('');
                    }}
                    className="block w-full text-sm text-slate-600
            file:mr-4 file:py-2 file:px-4 file:rounded-lg
            file:border-0 file:bg-blue-50 file:text-blue-700
            hover:file:bg-blue-100"
                />

                <button
                    type="submit"
                    disabled={!selectedFile || uploading}
                    className="mt-4 bg-blue-600 text-white px-5 py-2.5
            rounded-lg hover:bg-blue-700 disabled:opacity-50"
                >
                    {uploading ? 'Uploading...' : 'Upload Attachment'}
                </button>
            </form>

            {error && (
                <p className="mt-4 text-sm text-red-600">{error}</p>
            )}

            {message && (
                <p className="mt-4 text-sm text-emerald-600">{message}</p>
            )}

            <div className="mt-7">
                <h3 className="font-semibold text-slate-700 mb-3">
                    Uploaded Files
                </h3>

                {loading ? (
                    <p className="text-sm text-slate-500">Loading files...</p>
                ) : attachments.length === 0 ? (
                    <p className="text-sm text-slate-500">
                        No attachments uploaded yet.
                    </p>
                ) : (
                    <div className="space-y-3">
                        {attachments.map((attachment) => (
                            <div
                                key={attachment.id}
                                className="flex flex-col sm:flex-row sm:items-center
                  sm:justify-between gap-3 border border-slate-200
                  rounded-lg p-4"
                            >
                                <div>
                                    <p className="font-medium text-slate-800">
                                        📎 {attachment.fileName}
                                    </p>

                                    <p className="text-xs text-slate-500 mt-1">
                                        {formatFileSize(attachment.fileSize)}
                                        {' • '}
                                        {attachment.uploadedAt
                                            ? new Date(attachment.uploadedAt).toLocaleDateString()
                                            : ''}
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => handleDownload(attachment)}
                                    className="text-sm text-blue-600 font-semibold
                    hover:text-blue-800"
                                >
                                    Download ↓
                                </button>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}

export default ComplaintAttachments;
