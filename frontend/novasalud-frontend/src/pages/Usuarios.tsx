import React, { useEffect, useState } from 'react';
import api from '../api/axiosConfig';
import type { UsuarioSistema } from '../types/clinica';

export const Usuarios: React.FC = () => {
  const [usuarios, setUsuarios] = useState<UsuarioSistema[]>([]);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [nombreCompleto, setNombreCompleto] = useState('');
  const [rol, setRol] = useState('ROLE_RECEPCIONISTA');

  const cargarUsuarios = async () => {
    try {
      const { data } = await api.get('/usuarios');
      setUsuarios(data || []);
    } catch (err) {
      console.error('Error al cargar usuarios:', err);
    }
  };

  useEffect(() => {
    cargarUsuarios();
  }, []);

  const handleCrear = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/usuarios', { username, password, nombreCompleto, rol });
      setUsername('');
      setPassword('');
      setNombreCompleto('');
      cargarUsuarios();
    } catch {
      alert('No se pudo registrar el usuario. Verifique que el username no exista.');
    }
  };

  return (
    <div>
      <h2 style={{ color: '#2f7f7f', marginBottom: '20px' }}>Gestión de Usuarios y Roles</h2>

      <div style={{ background: 'white', padding: '20px', border: '1px solid #ddd', borderRadius: '6px', marginBottom: '25px', maxWidth: '650px' }}>
        <h4 style={{ marginTop: 0, fontSize: '16px', color: '#333' }}>Crear Nuevo Usuario</h4>
        <form onSubmit={handleCrear}>
          <div className="row mb-3">
            <div className="col-md-6">
              <label className="form-label fw-bold">Nombre Completo:</label>
              <input type="text" className="form-control" value={nombreCompleto} onChange={(e) => setNombreCompleto(e.target.value)} required />
            </div>
            <div className="col-md-6">
              <label className="form-label fw-bold">Rol:</label>
              <select className="form-select" value={rol} onChange={(e) => setRol(e.target.value)}>
                <option value="ROLE_ADMIN">Administrador (ROLE_ADMIN)</option>
                <option value="ROLE_RECEPCIONISTA">Recepcionista (ROLE_RECEPCIONISTA)</option>
                <option value="ROLE_MEDICO">Médico (ROLE_MEDICO)</option>
              </select>
            </div>
          </div>
          <div className="row mb-3">
            <div className="col-md-6">
              <label className="form-label fw-bold">Usuario (Login):</label>
              <input type="text" className="form-control" value={username} onChange={(e) => setUsername(e.target.value)} required />
            </div>
            <div className="col-md-6">
              <label className="form-label fw-bold">Contraseña:</label>
              <input type="password" className="form-control" value={password} onChange={(e) => setPassword(e.target.value)} required />
            </div>
          </div>
          <button type="submit" className="btn-clinica" style={{ padding: '8px 18px', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}>
            Registrar Usuario
          </button>
        </form>
      </div>

      <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', border: '1px solid #ddd' }}>
        <thead>
          <tr>
            <th style={{ padding: '10px' }}>ID</th>
            <th style={{ padding: '10px' }}>Nombre Completo</th>
            <th style={{ padding: '10px' }}>Usuario</th>
            <th style={{ padding: '10px' }}>Rol</th>
          </tr>
        </thead>
        <tbody>
          {usuarios.map((u) => (
            <tr key={u.id} style={{ borderBottom: '1px solid #ddd' }}>
              <td style={{ padding: '10px' }}>{u.id}</td>
              <td style={{ padding: '10px' }}>{u.nombreCompleto}</td>
              <td style={{ padding: '10px' }}>{u.username}</td>
              <td style={{ padding: '10px', fontWeight: 'bold', color: '#2f7f7f' }}>{u.rol}</td>
            </tr>
          ))}
          {usuarios.length === 0 && (
            <tr>
              <td colSpan={4} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                No hay usuarios cargados.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};