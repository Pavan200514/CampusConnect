
import { useState } from 'react';
import api from '../api/axios';

function KnowledgeAssistant() {

  const [question, setQuestion] = useState('');
  const [answer, setAnswer] = useState('');
  const [sources, setSources] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const askQuestion = async () => {

    if (!question.trim()) return;

    try {
      setLoading(true);
      setError('');
      setAnswer('');
      setSources([]);

      const response = await api.post('/api/knowledge/ask', {
        question: question.trim()
      });

      setAnswer(response.data.answer);
      setSources(response.data.sources || []);

    } catch (err) {
      console.error('Knowledge Assistant error:', err);

      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to get an answer. Please try again.'
      );

    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-100 p-8">

      <div className="max-w-3xl mx-auto">

        <h1 className="text-3xl font-bold text-blue-700">
          CampusConnect Knowledge Assistant
        </h1>

        <p className="mt-2 text-gray-600">
          Ask questions about hostel facilities, transport,
          college services and more.
        </p>

        <div className="mt-8 bg-white p-6 rounded-lg shadow">

          <label className="block font-semibold mb-2">
            Ask your question
          </label>

          <textarea
            value={question}
            onChange={(e) => setQuestion(e.target.value)}
            placeholder="Example: Students cannot connect to hostel Wi-Fi. What should they do?"
            className="w-full border rounded-lg p-3 min-h-32 focus:outline-none focus:ring-2 focus:ring-blue-500"
          />

          <button
            onClick={askQuestion}
            disabled={!question.trim() || loading}
            className="mt-4 bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 disabled:bg-gray-400"
          >
            {loading ? 'Thinking...' : 'Ask Assistant'}
          </button>

        </div>

        {error && (
          <div className="mt-6 bg-red-100 text-red-700 p-4 rounded-lg">
            {error}
          </div>
        )}

        {answer && (
          <div className="mt-6 bg-white p-6 rounded-lg shadow">

            <h2 className="text-xl font-bold text-gray-800">
              AI Answer
            </h2>

            <p className="mt-3 text-gray-700 whitespace-pre-line">
              {answer}
            </p>

            <div className="mt-5 border-t pt-4">

              <h3 className="font-semibold text-gray-800">
                Sources
              </h3>

              <ul className="mt-2 list-disc pl-5 text-gray-600">
                {sources.map((source, index) => (
                  <li key={index}>{source}</li>
                ))}
              </ul>

            </div>

          </div>
        )}

      </div>

    </div>
  );
}

export default KnowledgeAssistant;
