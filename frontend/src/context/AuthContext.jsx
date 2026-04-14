import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const token = localStorage.getItem('token');
    const username = localStorage.getItem('username');
    const rolesStr = localStorage.getItem('roles');

    let roles = [];
    try {
      roles = rolesStr ? JSON.parse(rolesStr) : [];
    } catch (e) {
      console.error("Failed to parse roles from localStorage", e);
      roles = [];
    }

    return token ? { token, username, roles } : null;
  });

  const login = (data) => {
    // Note: The backend returns jwtToken, username, and role (Set<String>)
    const token = data.jwtToken;
    const username = data.username;
    const roles = Array.isArray(data.role) ? data.role : Array.from(data.role || []);

    localStorage.setItem('token', token);
    localStorage.setItem('username', username);
    localStorage.setItem('roles', JSON.stringify(roles));

    setUser({ token, username, roles });
  };

  const logout = () => {
    localStorage.clear();
    setUser(null);
  };

  const isAdmin = () => {
    if (!user || !user.roles) return false;
    return user.roles.includes('ROLE_ADMIN');
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, isAdmin }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
