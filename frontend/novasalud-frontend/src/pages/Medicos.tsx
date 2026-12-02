import React, { useEffect, useState } from 'react';
import { medicoService } from '../services/medicoService';

export const Medicos: React.FC = () => {
  const [medicos, setMedicos] = useState<any[]>([]);

  useEffect(() => {
    const cargarMedicos = async () => {
      try {
        const data = await medicoService.listar();
        setMedicos(Array.isArray(data) ? data : []);
      } catch (err) {
        console.error('Error al cargar médicos:', err);
      }
    };
    cargarMedicos();
  }, []);

  return (
    <div>
      <h2 style={{ color: '#2f7f7f', margin: '0 0 20px 0' }}>Personal Médico de la Clínica</h2>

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
            const nombreEsp =
              typeof m.especialidad === 'object' && m.especialidad !== null
                ? m.especialidad.nombre
                : m.especialidad || 'Medicina General';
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
            <tr>
              <td colSpan={6} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                No hay médicos registrados actualmente en el sistema.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};
