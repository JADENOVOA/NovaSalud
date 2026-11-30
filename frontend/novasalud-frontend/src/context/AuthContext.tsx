import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import type { AuthUser } from '../types/clinica';

interface AuthContextType { user: AuthUser | null; login: (userData: AuthUser) => void; logout: () => void; hasRole: (...roles: string[]) => boolean; }
const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<AuthUser | null>(() => {
    try {
      const saved = localStorage.getItem('user');
      const parsed = saved ? JSON.parse(saved) as AuthUser : null;
      if (!parsed?.token) { localStorage.removeItem('user'); localStorage.removeItem('token'); return null; }
      return parsed;
    } catch { localStorage.removeItem('user'); localStorage.removeItem('token'); return null; }
  });

  const logout = useCallback(() => { localStorage.removeItem('token'); localStorage.removeItem('user'); setUser(null); }, []);
  const login = useCallback((userData: AuthUser) => {
    localStorage.setItem('token', userData.token);
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
  }, []);
  const hasRole = useCallback((...roles: string[]) => {
    if (!user?.rol) return false;
    const normalize = (role: string) => role.startsWith('ROLE_') ? role : `ROLE_${role}`;
    return roles.some(role => normalize(user.rol) === normalize(role));
  }, [user]);

  useEffect(() => {
    if (!user) return;
    let timer: ReturnType<typeof setTimeout>;
    const resetTimer = () => {
      clearTimeout(timer);
      timer = setTimeout(() => { window.alert('Su sesión ha expirado por inactividad (15 minutos).'); logout(); }, 15 * 60 * 1000);
    };
    const events: (keyof WindowEventMap)[] = ['mousemove', 'keydown', 'click', 'scroll', 'touchstart'];
    events.forEach(event => window.addEventListener(event, resetTimer, { passive: true }));
    resetTimer();
    return () => { clearTimeout(timer); events.forEach(event => window.removeEventListener(event, resetTimer)); };
  }, [user, logout]);

  return <AuthContext.Provider value={{ user, login, logout, hasRole }}>{children}</AuthContext.Provider>;
};
export const useAuth = () => { const ctx = useContext(AuthContext); if (!ctx) throw new Error('useAuth debe usarse dentro de AuthProvider'); return ctx; };
