import React, { useEffect, useState } from 'react';
import api from '../api/axiosConfig';
import type { Cita } from '../types/clinica';

export const Seguimiento: React.FC = () => {
  const [historial, setHistorial] = useState<Cita[]>([]);
  const [dniFiltro, setDniFiltro] = useState('');

  useEffect(() => {
    const cargarHistorial = async () => {
      try {
        const { data } = await api.get('/citas');
        const atendidas = (data || []).filter((c: Cita) =>
          ['ATENDIDO', 'ATENDIDA', 'CULMINADA'].includes(c.estado)
        );
        setHistorial(atendidas);
      } catch (err) {
        console.error('Error al cargar seguimiento:', err);
      }
    };
    cargarHistorial();
  }, []);

  const filtrado = historial.filter((h) =>
    (h.paciente?.dni || '').includes(dniFiltro) ||
    `${h.paciente?.nombre || ''} ${h.paciente?.apellido || ''}`.toLowerCase().includes(dniFiltro.toLowerCase())
  );

  return (
    <div>
      <h2 style={{ color: '#2f7f7f', margin: '0 0 20px 0' }}>Historial de Seguimiento Clínico</h2>

      <div className="mb-3" style={{ maxWidth: '350px' }}>
        <input
          type="text"
          className="form-control"
          placeholder="Filtrar por DNI o paciente..."
          value={dniFiltro}
          onChange={(e) => setDniFiltro(e.target.value)}
        />
      </div>

      <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', border: '1px solid #ddd' }}>
        <thead>
          <tr>
            <th style={{ padding: '10px' }}>DNI</th>
            <th style={{ padding: '10px' }}>Paciente</th>
            <th style={{ padding: '10px' }}>Médico Tratante</th>
            <th style={{ padding: '10px' }}>Especialidad</th>
            <th style={{ padding: '10px' }}>Fecha Atención</th>
            <th style={{ padding: '10px' }}>Diagnóstico / Plan de Seguimiento</th>
          </tr>
        </thead>
        <tbody>
          {filtrado.map((h) => (
            <tr key={h.id} style={{ borderBottom: '1px solid #ddd' }}>
              <td style={{ padding: '10px' }}>{h.paciente?.dni || '-'}</td>
              <td style={{ padding: '10px' }}>{h.paciente ? `${h.paciente.nombre} ${h.paciente.apellido}` : '-'}</td>
              <td style={{ padding: '10px' }}>{h.medico}</td>
              <td style={{ padding: '10px' }}>{h.especialidad}</td>
              <td style={{ padding: '10px' }}>{h.fecha}</td>
              <td style={{ padding: '10px', fontStyle: 'italic', color: '#2e7d32' }}>{h.diagnostico}</td>
            </tr>
          ))}
          {filtrado.length === 0 && (
            <tr>
              <td colSpan={6} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                No hay seguimientos registrados. Atienda citas en el módulo de Citas para generar historial.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};