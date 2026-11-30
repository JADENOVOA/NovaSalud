import React, { useEffect, useState } from 'react';
import api from '../api/axiosConfig';
import { useAuth } from '../context/AuthContext';
import type { Especialidad } from '../types/clinica';

export const Servicios: React.FC = () => {
  const { hasRole } = useAuth();
  const puedeAgregar = hasRole('ROLE_ADMIN', 'ROLE_RECEPCIONISTA');

  const [servicios, setServicios] = useState<Especialidad[]>([]);
  const [nombre, setNombre] = useState('');

  const cargarServicios = async () => {
    try {
      const { data } = await api.get('/servicios');
      setServicios(data || []);
    } catch (err) {
      console.error('Error al cargar servicios:', err);
    }
  };

  useEffect(() => {
    cargarServicios();
  }, []);

  const handleAgregar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!nombre.trim()) return;
    try {
      await api.post('/servicios', { nombre: nombre.trim() });
      setNombre('');
      cargarServicios();
    } catch (err) {
      alert('Error al registrar la especialidad.');
    }
  };

  return (
    <div>
      <h2 style={{ color: '#2f7f7f', marginBottom: '20px' }}>Servicios y Especialidades Médicas</h2>

      {puedeAgregar && (
        <div style={{ background: 'white', padding: '15px', border: '1px solid #ddd', borderRadius: '4px', marginBottom: '25px', maxWidth: '500px' }}>
          <h4 style={{ marginTop: 0, fontSize: '16px', color: '#333' }}>Registrar Nueva Especialidad</h4>
          <form onSubmit={handleAgregar} style={{ display: 'flex', gap: '10px' }}>
            <input
              type="text"
              className="form-control"
              placeholder="Nombre de la especialidad..."
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              required
            />
            <button type="submit" className="btn-clinica" style={{ padding: '8px 15px', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}>
              Agregar
            </button>
          </form>
        </div>
      )}

      <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', border: '1px solid #ddd' }}>
        <thead>
          <tr>
            <th style={{ width: '80px', padding: '10px' }}>N°</th>
            <th style={{ padding: '10px' }}>Especialidad / Servicio Clínico</th>
            <th style={{ padding: '10px' }}>Disponibilidad</th>
          </tr>
        </thead>
        <tbody>
          {servicios.map((s, idx) => (
            <tr key={s.id || idx} style={{ borderBottom: '1px solid #ddd' }}>
              <td style={{ padding: '10px' }}>{idx + 1}</td>
              <td style={{ padding: '10px' }}>{s.nombre}</td>
              <td style={{ padding: '10px', color: '#2e7d32', fontWeight: 'bold' }}>Disponible para Citas</td>
            </tr>
          ))}
          {servicios.length === 0 && (
            <tr>
              <td colSpan={3} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                No hay especialidades registradas.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};