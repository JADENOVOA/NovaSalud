import React, { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import api from '../api/axiosConfig';
import { useAuth } from '../context/AuthContext';

export const Login: React.FC = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault(); setError(''); setLoading(true);
    try {
      const { data } = await api.post('/auth/login', { username: username.trim(), password });
      if (!data?.token) throw new Error('El servidor no devolvió un token de acceso.');
      login({ token: data.token, username: data.username || username.trim(), rol: data.rol || '' });
      navigate('/dashboard', { replace: true });
    } catch (err: any) {
      setError(err.response?.data?.message || err.response?.data?.error || err.message || 'No se pudo iniciar sesión. Verifica tus credenciales y vuelve a intentarlo.');
    } finally { setLoading(false); }
  };

  return (
    <div className="login-page">
      <div className="login-decoration"><div className="login-decoration-content"><div className="login-brand-mark">N<span>+</span></div><p className="login-eyebrow">CUIDAMOS DE TI</p><h1>La salud, organizada con tecnología.</h1><p className="login-description">Una plataforma integrada para gestionar la atención, los pacientes y el equipo médico de NovaSalud.</p><div className="login-decoration-line" /></div></div>
      <div className="login-panel"><div className="login-card">
        <div className="login-mobile-brand"><span className="brand-mark">N<span>+</span></span><strong>NovaSalud</strong></div>
        <div className="login-heading"><span className="login-kicker">BIENVENIDO</span><h2>Iniciar sesión</h2><p>Ingresa tus datos para acceder al sistema.</p></div>
        {error && <div className="login-alert" role="alert">{error}</div>}
        {searchParams.get('logout') && <div className="login-success">Tu sesión se cerró correctamente.</div>}
        {searchParams.get('expired') && <div className="login-warning">Tu sesión expiró. Ingresa nuevamente.</div>}
        <form onSubmit={handleSubmit} className="login-form">
          <label htmlFor="username">Usuario</label><input id="username" type="text" autoComplete="username" placeholder="Ingresa tu usuario" value={username} onChange={e => setUsername(e.target.value)} required />
          <label htmlFor="password">Contraseña</label><input id="password" type="password" autoComplete="current-password" placeholder="Ingresa tu contraseña" value={password} onChange={e => setPassword(e.target.value)} required />
          <button type="submit" disabled={loading}>{loading ? 'Verificando acceso...' : 'Ingresar al sistema'} <span>→</span></button>
        </form>
        <p className="login-footnote">Acceso exclusivo para personal autorizado.</p>
      </div></div>
    </div>
  );
};
