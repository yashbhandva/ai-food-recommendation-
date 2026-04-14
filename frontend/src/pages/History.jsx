import { useState, useEffect } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import Navbar from '../components/Navbar';
import { CheckCircle, XCircle, ChevronDown, ChevronUp, Clock, Flame, RefreshCw } from 'lucide-react';

function MealSummary({ label, meal, emoji }) {
  if (!meal) return null;
  return (
    <div className="hist-meal">
      <span className="hist-meal-emoji">{emoji}</span>
      <div>
        <p className="hist-meal-label">{label}</p>
        <p className="hist-meal-name">{meal.name}</p>
        <p className="hist-meal-cal"><Flame size={12} /> {meal.calories} kcal · 🥩 {meal.protein}g · 🌾 {meal.carbs}g · 🧈 {meal.fat}g</p>
      </div>
    </div>
  );
}

function HistoryCard({ log }) {
  const [open, setOpen] = useState(false);
  const [parsed, setParsed] = useState(null);

  const toggle = () => {
    if (!open && !parsed && log.success) {
      try { setParsed(JSON.parse(log.response)); } catch { /* raw text */ }
    }
    setOpen(!open);
  };

  const date = new Date(log.createdAt);

  return (
    <div className={`hist-card ${log.success ? '' : 'hist-card-failed'}`}>
      <div className="hist-card-header" onClick={toggle}>
        <div className="hist-card-meta">
          {log.success
            ? <CheckCircle size={18} className="icon-success" />
            : <XCircle size={18} className="icon-danger" />}
          <div>
            <p className="hist-date">{date.toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric', year: 'numeric' })}</p>
            <p className="hist-time"><Clock size={12} /> {date.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })}</p>
          </div>
          {log.attemptCount > 1 && (
            <span className="hist-attempts"><RefreshCw size={11} /> {log.attemptCount} attempts</span>
          )}
        </div>
        <button className="hist-toggle">
          {open ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
        </button>
      </div>

      {open && (
        <div className="hist-card-body">
          {log.success && parsed ? (
            <>
              {parsed.healthSummary && (
                <p className="hist-summary">{parsed.healthSummary}</p>
              )}
              <div className="hist-meals">
                <MealSummary label="Breakfast" meal={parsed.breakfast} emoji="🌅" />
                <MealSummary label="Lunch" meal={parsed.lunch} emoji="☀️" />
                <MealSummary label="Dinner" meal={parsed.dinner} emoji="🌙" />
                <MealSummary label="Snacks" meal={parsed.snacks} emoji="🍎" />
              </div>
              {parsed.foodsToAvoid?.length > 0 && (
                <div className="hist-section">
                  <p className="hist-section-title">⚠️ Foods to Avoid</p>
                  <div className="tag-list">
                    {parsed.foodsToAvoid.map((f, i) => <span key={i} className="tag tag-danger">{f}</span>)}
                  </div>
                </div>
              )}
              {parsed.lifestyleTips?.length > 0 && (
                <div className="hist-section">
                  <p className="hist-section-title">💡 Lifestyle Tips</p>
                  <ul className="hist-tips">
                    {parsed.lifestyleTips.map((t, i) => <li key={i}>{t}</li>)}
                  </ul>
                </div>
              )}
            </>
          ) : (
            <p className="hist-error">{log.response}</p>
          )}
        </div>
      )}
    </div>
  );
}

export default function History() {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/api/food/history')
      .then((res) => {
        if (res.data?.success) setLogs(res.data.data || []);
        else toast.error(res.data?.message || 'Failed to load history');
      })
      .catch(() => toast.error('Failed to load history'))
      .finally(() => setLoading(false));
  }, []);

  const successful = logs.filter((l) => l.success).length;

  return (
    <>
      <Navbar />
      <div className="page-container">
        <div className="page-header">
          <h2>📋 Meal Plan History</h2>
          <p>All your previously generated meal plans.</p>
        </div>

        {loading ? (
          <div className="page-loader">Loading...</div>
        ) : logs.length === 0 ? (
          <div className="empty-state-box">
            <p>🍽️</p>
            <p>No meal plans generated yet.</p>
            <p>Go to Recommendations to generate your first meal plan!</p>
          </div>
        ) : (
          <>
            <div className="hist-stats">
              <div className="hist-stat">
                <span className="hist-stat-value">{logs.length}</span>
                <span className="hist-stat-label">Total Plans</span>
              </div>
              <div className="hist-stat">
                <span className="hist-stat-value icon-success">{successful}</span>
                <span className="hist-stat-label">Successful</span>
              </div>
              <div className="hist-stat">
                <span className="hist-stat-value icon-danger">{logs.length - successful}</span>
                <span className="hist-stat-label">Failed</span>
              </div>
            </div>

            <div className="hist-list">
              {logs.map((log) => <HistoryCard key={log.id} log={log} />)}
            </div>
          </>
        )}
      </div>
    </>
  );
}
