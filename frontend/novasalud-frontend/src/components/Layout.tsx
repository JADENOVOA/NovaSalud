import React, { useEffect, useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

interface LayoutProps { children: React.ReactNode; }

const menu: { to: string; label: string; icon: string; roles?: string[] }[] = [
  { to: '/dashboard', label: 'Inicio', icon: '⌂' },
  { to: '/pacientes', label: 'Pacientes', icon: '♙', roles: ['ROLE_ADMIN', 'ROLE_RECEPCIONISTA', 'ROLE_MEDICO'] },
  { to: '/citas', label: 'Citas', icon: '▦', roles: ['ROLE_ADMIN', 'ROLE_RECEPCIONISTA', 'ROLE_MEDICO'] },
  { to: '/medicos', label: 'Médicos', icon: '✚', roles: ['ROLE_ADMIN', 'ROLE_RECEPCIONISTA', 'ROLE_MEDICO'] },
  { to: '/servicios', label: 'Especialidades', icon: '✧', roles: ['ROLE_ADMIN', 'ROLE_RECEPCIONISTA', 'ROLE_MEDICO'] },
  { to: '/inventario', label: 'Inventario', icon: '▤', roles: ['ROLE_ADMIN'] },
  { to: '/reportes', label: 'Reportes', icon: '▥', roles: ['ROLE_ADMIN'] },
  { to: '/seguimiento', label: 'Seguimiento', icon: '◷', roles: ['ROLE_ADMIN', 'ROLE_MEDICO'] },
];

export const Layout: React.FC<LayoutProps> = ({ children }) => {
  const { user, logout, hasRole } = useAuth();
  const navigate = useNavigate();
  const [menuAbierto, setMenuAbierto] = useState(false);

  useEffect(() => {
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setMenuAbierto(false);
    };
    window.addEventListener('keydown', closeOnEscape);
    return () => window.removeEventListener('keydown', closeOnEscape);
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/login?logout=true', { replace: true });
  };

  const nombreRol = (rol?: string) => {
    const roles: Record<string, string> = {
      ROLE_ADMIN: 'Administrador', ADMIN: 'Administrador',
      ROLE_RECEPCIONISTA: 'Recepcionista', RECEPCIONISTA: 'Recepcionista',
      ROLE_MEDICO: 'Médico', MEDICO: 'Médico',
    };
    return roles[rol || ''] || rol || 'Usuario';
  };

  return (
    <div className="app-shell">
      {menuAbierto && <button className="sidebar-backdrop" aria-label="Cerrar menú" onClick={() => setMenuAbierto(false)} />}
      <aside className={`sidebar ${menuAbierto ? 'sidebar--open' : ''}`}>
        <div className="brand-block">
          <div className="brand-mark">N<span>+</span></div>
          <div><strong>NovaSalud</strong><small>GESTIÓN CLÍNICA</small></div>
        </div>
        <div className="sidebar-caption">MENÚ PRINCIPAL</div>
        <nav className="sidebar-nav" aria-label="Menú principal">
          {menu.filter(item => !item.roles || hasRole(...item.roles)).map(item => (
            <NavLink key={item.to} to={item.to} end={item.to === '/dashboard'} className={({ isActive }) => `nav-item ${isActive ? 'nav-item--active' : ''}`} onClick={() => setMenuAbierto(false)}>
              <span className="nav-icon" aria-hidden="true">{item.icon}</span><span>{item.label}</span>
            </NavLink>
          ))}
          {hasRole('ROLE_ADMIN') && <NavLink to="/usuarios" className={({ isActive }) => `nav-item ${isActive ? 'nav-item--active' : ''}`} onClick={() => setMenuAbierto(false)}><span className="nav-icon">♧</span><span>Usuarios</span></NavLink>}
        </nav>
        <div className="sidebar-bottom">
          <div className="profile-mini"><div className="profile-avatar">{(user?.username || 'U').charAt(0).toUpperCase()}</div><div className="profile-info"><strong>{user?.username || 'Usuario'}</strong><small>{nombreRol(user?.rol)}</small></div></div>
          <button type="button" className="logout-button" onClick={handleLogout}><span>↪</span> Cerrar sesión</button>
        </div>
      </aside>
      <section className="workspace">
        <header className="topbar">
          <button className="mobile-menu-button" onClick={() => setMenuAbierto(v => !v)} aria-label="Abrir menú" aria-expanded={menuAbierto}>☰</button>
          <div className="topbar-title"><span>NovaSalud</span><small> / Plataforma de gestión clínica</small></div>
          <div className="topbar-user"><span className="status-dot" /> Sistema operativo <div className="topbar-avatar">{(user?.username || 'U').charAt(0).toUpperCase()}</div></div>
        </header>
        <main className="page-content">{children}</main>
        <footer className="app-footer">© {new Date().getFullYear()} NovaSalud · Sistema de Gestión Clínica</footer>
      </section>
    </div>
  );
};
