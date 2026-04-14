import { useState, useEffect } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import Navbar from '../components/Navbar';
import { Users, FileText, ShieldCheck, ShieldOff, Send, ChevronDown, ChevronUp, Loader2, UserPlus, ChevronLeft, ChevronRight } from 'lucide-react';

const ROLES = ['ROLE_USER', 'ROLE_ADMIN'];
const PAGE_SIZE = 5;

function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;
  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', marginTop: '1rem' }}>
      <button className="btn-sm btn-secondary" onClick={() => onPageChange(page - 1)} disabled={page === 1}>
        <ChevronLeft size={14} />
      </button>
      {Array.from({ length: totalPages }, (_, i) => i + 1).map((p) => (
        <button
          key={p}
          className={`btn-sm ${p === page ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => onPageChange(p)}
        >
          {p}
        </button>
      ))}
      <button className="btn-sm btn-secondary" onClick={() => onPageChange(page + 1)} disabled={page === totalPages}>
        <ChevronRight size={14} />
      </button>
    </div>
  );
}

export default function Admin() {
  const [users, setUsers] = useState([]);
  const [logs, setLogs] = useState([]);
  const [query, setQuery] = useState('');
  const [aiResult, setAiResult] = useState(null);
  const [activeTab, setActiveTab] = useState('users');
  const [loading, setLoading] = useState(false);
  const [expandedLog, setExpandedLog] = useState(null);
  const [roleInputs, setRoleInputs] = useState({});
  const [userPage, setUserPage] = useState(1);
  const [logPage, setLogPage] = useState(1);

  const userTotalPages = Math.ceil(users.length / PAGE_SIZE);
  const logTotalPages = Math.ceil(logs.length / PAGE_SIZE);
  const pagedUsers = users.slice((userPage - 1) * PAGE_SIZE, userPage * PAGE_SIZE);
  const pagedLogs = logs.slice((logPage - 1) * PAGE_SIZE, logPage * PAGE_SIZE);

  useEffect(() => {
    if (activeTab === 'users') fetchUsers();
    if (activeTab === 'logs') fetchLogs();
  }, [activeTab]); // eslint-disable-line react-hooks/exhaustive-deps

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/admin/users');
      if (res.data?.success) {
        setUsers(res.data.data || []);
        setUserPage(1);
      } else {
        toast.error(res.data?.message || 'Failed to fetch users');
      }
    } catch (error) {
      toast.error('Connection error while fetching users');
    } finally {
      setLoading(false);
    }
  };

  const fetchLogs = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/admin/logs');
      if (res.data?.success) {
        setLogs(res.data.data || []);
        setLogPage(1);
      } else {
        toast.error(res.data?.message || 'Failed to fetch logs');
      }
    } catch (error) {
      toast.error('Connection error while fetching logs');
    } finally {
      setLoading(false);
    }
  };

  const handleBlockAction = async (userId, currentlyBlocked) => {
    const action = currentlyBlocked ? 'unblock' : 'block';
    try {
      const res = await api.patch(`/api/admin/users/${userId}/${action}`);
      if (res.data?.success) {
        toast.success(`User successfully ${action}ed`);
        setUsers(users.map(u => u.userId === userId ? res.data.data : u));
      } else {
        toast.error(res.data?.message || `Failed to ${action} user`);
      }
    } catch (error) {
      toast.error(`Error during user ${action}`);
    }
  };

  const handleAssignRole = async (userId) => {
    const role = roleInputs[userId]?.trim();
    if (!role) { toast.error('Please select a role'); return; }

    try {
      const res = await api.patch(`/api/admin/users/${userId}/role`, { role });
      if (res.data?.success) {
        toast.success('Role assigned successfully');
        setUsers(users.map(u => u.userId === userId ? res.data.data : u));
        setRoleInputs(prev => ({ ...prev, [userId]: '' }));
      } else {
        toast.error(res.data?.message || 'Failed to assign role');
      }
    } catch (error) {
      toast.error('Error assigning role');
    }
  };

  const handleAnalyze = async (e) => {
    e.preventDefault();
    setLoading(true);
    setAiResult(null);
    try {
      const res = await api.post('/api/admin/analyze', { query: query || 'Give me a full system health report.' });
      if (res.data?.success) {
        setAiResult(res.data.data);
        toast.success("Analysis complete");
      } else {
        toast.error(res.data?.message || 'Analysis failed');
      }
    } catch (error) {
      const msg = error.response?.data?.message || 'AI Analysis failed. Please try again.';
      toast.error(msg, { duration: 6000 });
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <Navbar />
      <div className="page-container">
        <div className="page-header">
          <h2>⚙️ Admin Dashboard</h2>
          <p>System monitoring, user management, and AI-powered analytics.</p>
        </div>

        <div className="tabs">
          {[
            { id: 'users', label: 'Users', icon: <Users size={16} /> },
            { id: 'logs', label: 'AI Logs', icon: <FileText size={16} /> },
            { id: 'analyze', label: 'AI Analyze', icon: <Send size={16} /> }
          ].map((tab) => (
            <button
              key={tab.id}
              className={`tab-btn ${activeTab === tab.id ? 'active' : ''}`}
              onClick={() => setActiveTab(tab.id)}
            >
              {tab.icon}
              {tab.label}
            </button>
          ))}
        </div>

        {activeTab === 'users' && (
          <div className="admin-table-wrap">
            {loading ? (
              <div className="empty-state"><Loader2 className="spinner" /> Loading users...</div>
            ) : (
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Username</th>
                    <th>Email</th>
                    <th>Roles</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.length > 0 ? pagedUsers.map((u) => (
                    <tr key={u.userId}>
                      <td>#{u.userId}</td>
                      <td><strong>{u.username}</strong></td>
                      <td>{u.email}</td>
                      <td>
                        <div className="tag-list">
                          {u.roles?.map((r, i) => (
                            <span key={i} className="tag tag-info">{r.name}</span>
                          ))}
                        </div>
                      </td>
                      <td>
                        <span className={`badge ${!u.blocked ? 'badge-green' : 'badge-red'}`}>
                          {!u.blocked ? 'Active' : 'Blocked'}
                        </span>
                      </td>
                      <td style={{ display: 'flex', gap: '0.5rem' }}>
                        <button
                          className={`btn-sm ${!u.blocked ? 'btn-danger' : 'btn-success'}`}
                          onClick={() => handleBlockAction(u.userId, u.blocked)}
                        >
                          {!u.blocked ? <><ShieldOff size={13} /> Block</> : <><ShieldCheck size={13} /> Unblock</>}
                        </button>
                        <div style={{ display: 'flex', gap: '0.25rem' }}>
                          <select
                            value={roleInputs[u.userId] || ''}
                            onChange={(e) => setRoleInputs(prev => ({ ...prev, [u.userId]: e.target.value }))}
                            style={{ fontSize: '0.75rem', padding: '0.2rem 0.4rem', borderRadius: '4px', border: '1px solid var(--border)', background: 'var(--card)', color: 'var(--text)' }}
                          >
                            <option value="">Select role</option>
                            {ROLES.map(r => <option key={r} value={r}>{r}</option>)}
                          </select>
                          <button className="btn-sm btn-success" onClick={() => handleAssignRole(u.userId)}>
                            <UserPlus size={13} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  )) : (
                    <tr><td colSpan="6" className="empty-state">No users found.</td></tr>
                  )}
                </tbody>
              </table>
            )}
            <Pagination page={userPage} totalPages={userTotalPages} onPageChange={setUserPage} />
          </div>
        )}

        {activeTab === 'logs' && (
          <div className="logs-list">
            {loading ? (
              <div className="empty-state"><Loader2 className="spinner" /> Loading logs...</div>
            ) : logs.length > 0 ? pagedLogs.map((log, i) => (
              <div key={log.id || i} className="log-item">
                <div className="log-header" onClick={() => setExpandedLog(expandedLog === i ? null : i)}>
                  <div>
                    <span className="badge badge-green">@{log.username}</span>
                    <span className="log-time">{new Date(log.createdAt).toLocaleString()}</span>
                  </div>
                  {expandedLog === i ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
                </div>
                {expandedLog === i && (
                  <div className="log-body">
                    <div>
                      <strong>Prompt:</strong>
                      <p style={{ marginTop: '0.25rem', whiteSpace: 'pre-wrap' }}>{log.prompt}</p>
                    </div>
                    <div style={{ marginTop: '0.75rem', borderTop: '1px solid var(--border)', paddingTop: '0.75rem' }}>
                      <strong>AI Response:</strong>
                      <p style={{ marginTop: '0.25rem', whiteSpace: 'pre-wrap' }}>{log.response}</p>
                    </div>
                  </div>
                )}
              </div>
            )) : (
              <p className="empty-state">No recommendation logs found.</p>
            )}
            <Pagination page={logPage} totalPages={logTotalPages} onPageChange={(p) => { setLogPage(p); setExpandedLog(null); }} />
          </div>
        )}

        {activeTab === 'analyze' && (
          <div className="analyze-section">
            <form onSubmit={handleAnalyze} className="analyze-form">
              <input
                type="text"
                placeholder="Ask AI: 'Who is the most active user?' or 'System status summary'..."
                value={query}
                onChange={(e) => setQuery(e.target.value)}
              />
              <button type="submit" className="btn-primary" disabled={loading}>
                {loading ? <Loader2 className="spinner" /> : <><Send size={15} /> Analyze</>}
              </button>
            </form>

            {aiResult && (
              <div className="ai-result">
                <div className="ai-result-header">
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                     <span className={`badge ${aiResult.systemStatus === 'healthy' ? 'badge-green' : 'badge-yellow'}`}>
                        System {aiResult.systemStatus}
                      </span>
                      <h4 style={{ margin: 0 }}>AI System Insight</h4>
                  </div>
                  <p style={{ marginTop: '1rem', fontStyle: 'italic', color: 'var(--text)' }}>"{aiResult.summary}"</p>
                </div>

                {aiResult.analytics && (
                  <div className="analytics-grid">
                    {Object.entries(aiResult.analytics).map(([k, v]) => (
                      <div key={k} className="analytics-card">
                        <span className="analytics-label">{k.replace(/([A-Z])/g, ' $1')}</span>
                        <span className="analytics-value">
                          {Array.isArray(v) ? v.join(', ') || '—' : (v ?? '—')}
                        </span>
                      </div>
                    ))}
                  </div>
                )}

                <div className="info-grid">
                  {aiResult.riskAlerts?.length > 0 && (
                    <div className="info-card">
                      <h3>⚠️ Risk Alerts</h3>
                      <div className="tag-list">
                        {aiResult.riskAlerts.map((item, i) => <span key={i} className="tag tag-danger">{item}</span>)}
                      </div>
                    </div>
                  )}

                  {aiResult.actionableInsights?.length > 0 && (
                    <div className="info-card">
                      <h3>💡 Insights</h3>
                      <ul>
                        {aiResult.actionableInsights.map((item, i) => <li key={i}>{item}</li>)}
                      </ul>
                    </div>
                  )}

                  {aiResult.flaggedUsers?.length > 0 && (
                    <div className="info-card">
                      <h3>🚩 Flagged Users</h3>
                      <div className="tag-list">
                        {aiResult.flaggedUsers.map((item, i) => <span key={i} className="tag tag-warning">{item}</span>)}
                      </div>
                    </div>
                  )}

                  {aiResult.improvementSuggestions?.length > 0 && (
                    <div className="info-card info-card-full">
                      <h3>🔧 Recommendations</h3>
                      <ul>
                        {aiResult.improvementSuggestions.map((item, i) => <li key={i}>{item}</li>)}
                      </ul>
                    </div>
                  )}
                </div>
              </div>
            )}
          </div>
        )}
      </div>
    </>
  );
}
