import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Utensils, User, LogOut, Menu, X, ShieldCheck, History } from 'lucide-react';
import { useState } from 'react';

export default function Navbar() {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [open, setOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const links = [
    { to: '/dashboard', label: 'Recommendations', icon: <Utensils size={16} /> },
    { to: '/history', label: 'History', icon: <History size={16} /> },
    { to: '/profile', label: 'Profile', icon: <User size={16} /> },
    ...(isAdmin() ? [{ to: '/admin', label: 'Admin', icon: <ShieldCheck size={16} /> }] : []),
  ];

  const isActive = (path) => location.pathname === path;

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <Utensils size={22} />
        <span>FoodAI</span>
      </div>

      <button className="menu-toggle" onClick={() => setOpen(!open)}>
        {open ? <X size={22} /> : <Menu size={22} />}
      </button>

      <div className={`nav-links ${open ? 'open' : ''}`}>
        {links.map((l) => (
          <Link
            key={l.to}
            to={l.to}
            className={`nav-link ${isActive(l.to) ? 'active' : ''}`}
            onClick={() => setOpen(false)}
          >
            {l.icon} {l.label}
          </Link>
        ))}
        <span className="nav-username">👤 {user?.username}</span>
        <button className="btn-logout" onClick={handleLogout}>
          <LogOut size={16} /> Logout
        </button>
      </div>
    </nav>
  );
}
