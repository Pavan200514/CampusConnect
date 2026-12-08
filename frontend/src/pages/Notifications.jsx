import { useEffect, useState } from 'react';
import api from '../api/axios';

function Notifications() {
    const [notifications, setNotifications] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        fetchNotifications();
    }, []);

    const fetchNotifications = async () => {
        try {
            const response = await api.get('/api/notifications/my');
            setNotifications(response.data);
        } catch (error) {
            setError('Unable to load notifications.');
        } finally {
            setLoading(false);
        }
    };
    const markAsRead = async (id) => {
        try {
            await api.put(`/api/notifications/${id}/read`);

            setNotifications((previousNotifications) =>
                previousNotifications.map((notification) =>
                    notification.id === id
                        ? { ...notification, read: true }
                        : notification
                )
            );
        } catch (error) {
            setError('Unable to mark notification as read.');
        }
    };

    return (
        <div className="min-h-screen bg-slate-50 p-8">

            <h1 className="text-3xl font-bold text-slate-800">
                Notifications
            </h1>

            <p className="mt-2 text-slate-500">
                Stay updated on your complaints.
            </p>

            {loading && (
                <p className="mt-6 text-slate-500">
                    Loading notifications...
                </p>
            )}

            {error && (
                <p className="mt-6 text-red-600">
                    {error}
                </p>
            )}

            {!loading && !error && notifications.length === 0 && (
                <div className="mt-8 rounded-xl bg-white p-8 text-center shadow-sm">
                    <h2 className="text-lg font-semibold text-slate-700">
                        No notifications yet
                    </h2>
                    <p className="mt-2 text-slate-500">
                        We'll notify you when there are updates to your complaints.
                    </p>
                </div>
            )}

            <div className="mt-6 space-y-4">
                {notifications.map((notification) => (
                    <div
                        key={notification.id}
                        className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
                    >
                        <h2 className="font-semibold text-slate-800">
                            {notification.title}
                        </h2>

                        <p className="mt-2 text-slate-600">
                            {notification.message}
                        </p>

                        <p className="mt-3 text-xs text-slate-400">
                            {new Date(notification.createdAt).toLocaleString()}
                        </p>

                        <div className="mt-4 flex items-center justify-between">

                            <span
                                className={`text-xs font-medium ${notification.read
                                        ? 'text-slate-400'
                                        : 'text-blue-600'
                                    }`}
                            >
                                {notification.read ? 'Read' : 'Unread'}
                            </span>

                            {!notification.read && (
                                <button
                                    onClick={() => markAsRead(notification.id)}
                                    className="rounded-lg bg-blue-600 px-4 py-2 text-sm text-white hover:bg-blue-700"
                                >
                                    Mark as Read
                                </button>
                            )}

                        </div>
                    </div>
                ))}
            </div>

        </div>
    );
}

export default Notifications;