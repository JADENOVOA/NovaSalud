import React, { useEffect, useState } from 'react';
import { pacienteService } from '../services/pacienteService';
import { citaService } from '../services/citaService';
import { medicoService } from '../services/medicoService';
import type { Cita, Paciente, Medico } from '../types/clinica';

export const Dashboard: React.FC = () => {
  const [pacientes, setPacientes] = useState<Paciente[]>([]);
  const [citas, setCitas] = useState<Cita[]>([]);
  const [medicos, setMedicos] = useState<Medico[]>([]);

  useEffect(() => {
    const cargarDatos = async () => {
      try {
        const [pacientes, citas, medicos] = await Promise.all([
          pacienteService.listar(), citaService.listar(), medicoService.listar(),
        ]);
        setPacientes(pacientes || []);
        setCitas(citas || []);
        setMedicos(medicos || []);
      } catch (err) {
        console.error('Error cargando resumen del dashboard:', err);
      }
    };
    cargarDatos();
  }, []);

  const hoy = new Date().toLocaleDateString('en-CA'); // Devuelve YYYY-MM-DD en hora local
  const citasHoy = citas.filter((c) => c.fecha === hoy).length;
  const pendientes = citas.filter((c) =>
    c.estado === 'PROGRAMADA'
  ).length;
  const proximasCitas = [...citas].sort((a, b) => `${a.fecha || ''} ${a.hora || ''}`.localeCompare(`${b.fecha || ''} ${b.hora || ''}`)).slice(0, 6);

  return (
    <div>
      <h2 style={{ margin: 0, fontSize: '22px', color: '#333' }}>Panel principal</h2>
      <p style={{ color: '#666', marginTop: '4px', marginBottom: '25px', fontSize: '14px' }}>
        Resumen general de la clínica.
      </p>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '15px', marginBottom: '30px' }}>
        <div style={{ background: 'white', border: '1px solid #e0e0e0', borderRadius: '6px', padding: '20px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '14px', marginBottom: '8px' }}>Pacientes</div>
          <div style={{ color: '#2f7f7f', fontSize: '32px', fontWeight: 'bold' }}>{pacientes.length}</div>
        </div>

        <div style={{ background: 'white', border: '1px solid #e0e0e0', borderRadius: '6px', padding: '20px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '14px', marginBottom: '8px' }}>Citas de hoy</div>
          <div style={{ color: '#2f7f7f', fontSize: '32px', fontWeight: 'bold' }}>{citasHoy}</div>
        </div>

        <div style={{ background: 'white', border: '1px solid #e0e0e0', borderRadius: '6px', padding: '20px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '14px', marginBottom: '8px' }}>Médicos</div>
          <div style={{ color: '#2f7f7f', fontSize: '32px', fontWeight: 'bold' }}>{medicos.length}</div>
        </div>

        <div style={{ background: 'white', border: '1px solid #e0e0e0', borderRadius: '6px', padding: '20px', textAlign: 'center' }}>
          <div style={{ color: '#666', fontSize: '14px', marginBottom: '8px' }}>Pendientes</div>
          <div style={{ color: '#2f7f7f', fontSize: '32px', fontWeight: 'bold' }}>{pendientes}</div>
        </div>
      </div>

      <div style={{ background: 'white', border: '1px solid #e0e0e0', borderRadius: '6px', overflow: 'hidden' }}>
        <div style={{ padding: '12px 16px', fontWeight: 'bold', borderBottom: '1px solid #e0e0e0', color: '#333' }}>
          Próximas citas
        </div>

        <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr>
              <th style={{ padding: '10px', textAlign: 'left' }}>Paciente</th>
              <th style={{ padding: '10px', textAlign: 'left' }}>Especialidad</th>
              <th style={{ padding: '10px', textAlign: 'left' }}>Médico</th>
              <th style={{ padding: '10px', textAlign: 'left' }}>Fecha / Hora</th>
              <th style={{ padding: '10px', textAlign: 'left' }}>Estado</th>
            </tr>
          </thead>
          <tbody>
            {proximasCitas.map((c) => (
              <tr key={c.id} style={{ borderBottom: '1px solid #eee' }}>
                <td style={{ padding: '10px' }}>
                  {c.paciente ? `${c.paciente.nombre} ${c.paciente.apellido}` : '-'}
                </td>
                <td style={{ padding: '10px' }}>{c.especialidad}</td>
                <td style={{ padding: '10px' }}>{c.medico}</td>
                <td style={{ padding: '10px' }}>{`${c.fecha} ${c.hora}`}</td>
                <td style={{ padding: '10px' }}>
                  <span style={{ color: c.estado === 'CANCELADA' ? 'red' : c.estado === 'ATENDIDA' ? '#1976d2' : '#2e7d32', fontWeight: 'bold' }}>
                    {c.estado}
                  </span>
                </td>
              </tr>
            ))}
            {proximasCitas.length === 0 && (
              <tr>
                <td colSpan={5} style={{ textAlign: 'center', color: '#888', padding: '20px' }}>
                  No hay citas registradas en el sistema.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
