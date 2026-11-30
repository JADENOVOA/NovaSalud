import React, { useEffect, useState } from 'react';
import api from '../api/axiosConfig';
import type { Cita } from '../types/clinica';

export const Reportes: React.FC = () => {
  const [citas, setCitas] = useState<Cita[]>([]);

  useEffect(() => {
    const cargarCitas = async () => {
      try {
        const { data } = await api.get('/citas');
        setCitas(data || []);
      } catch (err) {
        console.error('Error al cargar reportes:', err);
      }
    };
    cargarCitas();
  }, []);

  const totalCitas = citas.length;
  const programadas = citas.filter((c) =>
    ['PROGRAMADA', 'PENDIENTE', 'CONFIRMADA'].includes(c.estado)
  ).length;
  const atendidas = citas.filter((c) =>
    ['ATENDIDO', 'ATENDIDA', 'CULMINADA'].includes(c.estado)
  ).length;
  const canceladas = citas.filter((c) => c.estado === 'CANCELADA').length;
  const citasAtendidas = citas.filter((c) =>
    ['ATENDIDO', 'ATENDIDA', 'CULMINADA'].includes(c.estado)
  );

  return (
    <div>
      <h2 style={{ color: '#2f7f7f', margin: '0 0 20px 0' }}>Módulo de Reportes Clínicos</h2>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '15px', marginBottom: '25px' }}>
        <div style={{ background: 'white', border: '1px solid #ddd', padding: '15px', borderRadius: '6px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '13px' }}>Total Citas</div>
          <div style={{ fontSize: '24px', fontWeight: 'bold', color: '#333' }}>{totalCitas}</div>
        </div>
        <div style={{ background: 'white', border: '1px solid #ddd', padding: '15px', borderRadius: '6px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '13px' }}>Programadas</div>
          <div style={{ fontSize: '24px', fontWeight: 'bold', color: '#2e7d32' }}>{programadas}</div>
        </div>
        <div style={{ background: 'white', border: '1px solid #ddd', padding: '15px', borderRadius: '6px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '13px' }}>Atendidas</div>
          <div style={{ fontSize: '24px', fontWeight: 'bold', color: '#1976d2' }}>{atendidas}</div>
        </div>
        <div style={{ background: 'white', border: '1px solid #ddd', padding: '15px', borderRadius: '6px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '13px' }}>Canceladas</div>
          <div style={{ fontSize: '24px', fontWeight: 'bold', color: '#d32f2f' }}>{canceladas}</div>
        </div>
      </div>

      <div style={{ background: 'white', border: '1px solid #ddd', borderRadius: '6px', overflow: 'hidden' }}>
        <div style={{ padding: '12px 16px', fontWeight: 'bold', borderBottom: '1px solid #ddd', color: '#333' }}>
          Reporte de Atenciones Realizadas
        </div>
        <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr>
              <th style={{ padding: '10px' }}>Paciente</th>
              <th style={{ padding: '10px' }}>Especialidad</th>
              <th style={{ padding: '10px' }}>Médico</th>
              <th style={{ padding: '10px' }}>Fecha</th>
              <th style={{ padding: '10px' }}>Diagnóstico</th>
            </tr>
          </thead>
          <tbody>
            {citasAtendidas.map((c) => (
              <tr key={c.id} style={{ borderBottom: '1px solid #eee' }}>
                <td style={{ padding: '10px' }}>{c.paciente ? `${c.paciente.nombre} ${c.paciente.apellido}` : '-'}</td>
                <td style={{ padding: '10px' }}>{c.especialidad}</td>
                <td style={{ padding: '10px' }}>{c.medico}</td>
                <td style={{ padding: '10px' }}>{c.fecha}</td>
                <td style={{ padding: '10px' }}>{c.diagnostico || '-'}</td>
              </tr>
            ))}
            {citasAtendidas.length === 0 && (
              <tr>
                <td colSpan={5} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                  No se registran atenciones culminadas todavía.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};