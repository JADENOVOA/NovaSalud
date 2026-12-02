import React, { useEffect, useState } from 'react';
import { medicoService } from '../services/medicoService';
import { catalogoService } from '../services/catalogoService';
import { useAuth } from '../context/AuthContext';
import type { Especialidad } from '../types/clinica';

export const Medicos: React.FC = () => {
  const { hasRole } = useAuth();
  const esAdmin = hasRole('ROLE_ADMIN');

  const [medicos, setMedicos] = useState<any[]>([]);
  const [especialidades, setEspecialidades] = useState<Especialidad[]>([]);
  const [mostrarForm, setMostrarForm] = useState(false);
  const [nombre, setNombre] = useState('');
  const [especialidadId, setEspecialidadId] = useState('');
  const [tarifa, setTarifa] = useState('');
  const [cupos, setCupos] = useState('');
  const [error, setError] = useState('');

  const cargar = async () => {
    try {
      const data = await medicoService.listar();
      setMedicos(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Error al cargar médicos:', err);
    }
  };

  useEffect(() => {
    cargar();
    if (esAdmin) catalogoService.listarEspecialidades().then(r => setEspecialidades(r || [])).catch(() => {});
  }, [esAdmin]);

  const handleGuardar = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await medicoService.crear({
        nombre: nombre.trim(),
        especialidadId: Number(especialidadId),
        tarifa: Number(tarifa),
        cupos: Number(cupos),
      });
      setMostrarForm(false);
      setNombre(''); setEspecialidadId(''); setTarifa(''); setCupos('');
      cargar();
    } catch (err: any) {
      const d = err.response?.data;
      setError(d?.mensaje || (d?.errores && Object.values(d.errores).join('. ')) || d?.message || 'No se pudo registrar el médico.');
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px', flexWrap: 'wrap', gap: '10px' }}>
        <h2 style={{ color: '#2f7f7f', margin: 0 }}>Personal Médico de la Clínica</h2>
        {esAdmin && !mostrarForm && (
          <button onClick={() => setMostrarForm(true)} className="btn-clinica"
            style={{ padding: '10px 18px', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}>
            + Agregar Médico
          </button>
        )}
      </div>

      {mostrarForm && (
        <div style={{ background: 'white', padding: '25px', borderRadius: '6px', border: '1px solid #ddd', maxWidth: '580px', marginBottom: '25px' }}>
          <h4 style={{ color: '#2f7f7f', marginBottom: '15px' }}>Nuevo Médico</h4>
          {error && <div className="alert alert-danger py-2">{error}</div>}
          <form onSubmit={handleGuardar}>
            <div className="mb-3">
              <label className="form-label fw-bold">Nombre:</label>
              <input className="form-control" value={nombre} onChange={e => setNombre(e.target.value)} placeholder="Dra. Ana Rojas" required />
            </div>
            <div className="mb-3">
              <label className="form-label fw-bold">Especialidad:</label>
              <select className="form-select" value={especialidadId} onChange={e => setEspecialidadId(e.target.value)} required>
                <option value="">-- Seleccione Especialidad --</option>
                {especialidades.map(esp => <option key={esp.id} value={esp.id}>{esp.nombre}</option>)}
              </select>
            </div>
            <div className="row">
              <div className="col mb-3">
                <label className="form-label fw-bold">Tarifa (S/):</label>
                <input type="number" min="1" step="0.01" className="form-control" value={tarifa} onChange={e => setTarifa(e.target.value)} required />
              </div>
              <div className="col mb-3">
                <label className="form-label fw-bold">Cupos / día:</label>
                <input type="number" min="0" className="form-control" value={cupos} onChange={e => setCupos(e.target.value)} required />
              </div>
            </div>
            <button type="submit" className="btn-clinica" style={{ padding: '10px 18px', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}>Guardar Médico</button>{' '}
            <button type="button" className="btn btn-secondary" onClick={() => { setMostrarForm(false); setError(''); }}>Cancelar</button>
          </form>
        </div>
      )}

      <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', border: '1px solid #ddd' }}>
        <thead>
          <tr>
            <th style={{ width: '70px', padding: '10px', textAlign: 'left' }}>N°</th>
            <th style={{ padding: '10px', textAlign: 'left' }}>Nombre del Profesional</th>
            <th style={{ padding: '10px', textAlign: 'left' }}>Especialidad</th>
            <th style={{ padding: '10px', textAlign: 'left' }}>Cupos / Día</th>
            <th style={{ padding: '10px', textAlign: 'left' }}>Tarifa</th>
            <th style={{ padding: '10px', textAlign: 'left' }}>Estado</th>
          </tr>
        </thead>
        <tbody>
          {medicos.map((m, idx) => {
            const nombreEsp = typeof m.especialidad === 'object' && m.especialidad !== null
              ? m.especialidad.nombre : m.especialidad || 'Medicina General';
            return (
              <tr key={m.id || idx} style={{ borderBottom: '1px solid #ddd' }}>
                <td style={{ padding: '10px' }}>{idx + 1}</td>
                <td style={{ padding: '10px', fontWeight: 'bold' }}>{m.nombre || m.nombreCompleto}</td>
                <td style={{ padding: '10px' }}>{nombreEsp}</td>
                <td style={{ padding: '10px' }}>{m.cupos ?? 15}</td>
                <td style={{ padding: '10px' }}>S/ {(m.tarifa ?? 60).toFixed(2)}</td>
                <td style={{ padding: '10px', color: '#2e7d32', fontWeight: 'bold' }}>Activo</td>
              </tr>
            );
          })}
          {medicos.length === 0 && (
            <tr><td colSpan={6} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>No hay médicos registrados actualmente en el sistema.</td></tr>
          )}
        </tbody>
      </table>
    </div>
  );
};