import React, { useEffect, useState } from 'react';
import { citaService } from '../services/citaService';
import { pacienteService } from '../services/pacienteService';
import { medicoService } from '../services/medicoService';
import { catalogoService } from '../services/catalogoService';
import { useAuth } from '../context/AuthContext';
import type { Cita, Paciente, Especialidad, Medico } from '../types/clinica';

export const Citas: React.FC = () => {
  const { hasRole } = useAuth();
  const puedeAgendar = hasRole('ROLE_ADMIN', 'ROLE_RECEPCIONISTA');
  const puedeAtender = hasRole('ROLE_MEDICO', 'ROLE_ADMIN');

  const [citas, setCitas] = useState<Cita[]>([]);
  const [pacientes, setPacientes] = useState<Paciente[]>([]);
  const [especialidades, setEspecialidades] = useState<Especialidad[]>([]);
  const [medicos, setMedicos] = useState<Medico[]>([]);

  const [mostrarForm, setMostrarForm] = useState(false);
  const [pacienteId, setPacienteId] = useState('');
  const [especialidad, setEspecialidad] = useState('');
  const [medico, setMedico] = useState('');
  const [fecha, setFecha] = useState('');
  const [hora, setHora] = useState('');
  const [error, setError] = useState('');

  // Diagnósticos por fila para el médico
  const [diagnosticos, setDiagnosticos] = useState<Record<number, string>>({});

  const cargarTodo = async () => {
    try {
      const [resC, resP, resE, resM] = await Promise.all([
        citaService.listar(),
        pacienteService.listar(),
        catalogoService.listarEspecialidades(),
        medicoService.listar(),
      ]);
      setCitas(resC || []);
      setPacientes(resP || []);
      setEspecialidades(resE || []);
      setMedicos(resM || []);
    } catch (err) {
      console.error('Error cargando citas:', err);
    }
  };

  useEffect(() => {
    cargarTodo();
  }, []);

  const handleAgendar = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await citaService.crear({
        pacienteId: Number(pacienteId),
        especialidadId: Number(especialidad),
        medicoId: Number(medico),
        fecha,
        hora,
      });
      setMostrarForm(false);
      setPacienteId('');
      setEspecialidad('');
      setMedico('');
      setFecha('');
      setHora('');
      cargarTodo();
    } catch (err: any) {
      setError(err.response?.data?.message || err.response?.data?.error || 'No se pudo agendar la cita. Verifique disponibilidad de horario.');
    }
  };

  const handleCancelar = async (id?: number) => {
    if (!id || !window.confirm('¿Seguro que desea cancelar la cita?')) return;
    try {
      await citaService.cancelar(id);
      cargarTodo();
    } catch (err) {
      alert('Error al cancelar la cita.');
    }
  };

  const handleAtender = async (e: React.FormEvent, id?: number) => {
    e.preventDefault();
    if (!id) return;
    const diag = diagnosticos[id]?.trim();
    if (!diag) return;
    try {
      await citaService.atender(id, diag);
      setDiagnosticos((prev) => ({ ...prev, [id]: '' }));
      cargarTodo();
    } catch (err) {
      alert('Error al registrar la atención médica.');
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px', flexWrap: 'wrap', gap: '10px' }}>
        <h2 style={{ color: '#2f7f7f', margin: 0 }}>Control de Citas</h2>
        {puedeAgendar && !mostrarForm && (
          <button
            onClick={() => setMostrarForm(true)}
            className="btn-clinica"
            style={{ padding: '10px 18px', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}
          >
            + Agendar Nueva Cita
          </button>
        )}
      </div>

      {mostrarForm && (
        <div style={{ background: 'white', padding: '25px', borderRadius: '6px', border: '1px solid #ddd', maxWidth: '580px', marginBottom: '25px' }}>
          <h4 style={{ color: '#2f7f7f', marginBottom: '15px' }}>Agendar Nueva Cita</h4>
          {error && <div className="alert alert-danger py-2">{error}</div>}
          <form onSubmit={handleAgendar}>
            <div className="mb-3">
              <label className="form-label fw-bold">Paciente:</label>
              <select className="form-select" value={pacienteId} onChange={(e) => setPacienteId(e.target.value)} required>
                <option value="">-- Seleccione un paciente --</option>
                {pacientes.map((p) => (
                  <option key={p.id} value={p.id}>
                    {`${p.dni} - ${p.nombre} ${p.apellido}`}
                  </option>
                ))}
              </select>
            </div>

            <div className="mb-3">
              <label className="form-label fw-bold">Especialidad Médica:</label>
              <select className="form-select" value={especialidad} onChange={(e) => { setEspecialidad(e.target.value); setMedico(''); }} required>
                <option value="">-- Seleccione Especialidad --</option>
                {especialidades.map((e) => (
                  <option key={e.id} value={e.id}>
                    {e.nombre}
                  </option>
                ))}
              </select>
            </div>

            <div className="mb-3">
              <label className="form-label fw-bold">Médico Asignado:</label>
              <select className="form-select" value={medico} onChange={(e) => setMedico(e.target.value)} required>
                <option value="">-- Seleccione Médico --</option>
                {medicos.filter((m) => !especialidad || String(m.especialidadId) === especialidad).map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.nombre || m.nombreCompleto || 'Médico'}
                  </option>
                ))}
              </select>
            </div>

            <div className="row mb-3">
              <div className="col-md-6">
                <label className="form-label fw-bold">Fecha:</label>
                <input type="date" className="form-control" value={fecha} onChange={(e) => setFecha(e.target.value)} required />
              </div>
              <div className="col-md-6">
                <label className="form-label fw-bold">Hora:</label>
                <input type="time" className="form-control" value={hora} onChange={(e) => setHora(e.target.value)} required />
              </div>
            </div>

            <div className="d-flex gap-2">
              <button type="submit" className="btn-clinica" style={{ padding: '8px 18px', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}>
                Agendar Cita
              </button>
              <button type="button" className="btn btn-secondary" onClick={() => setMostrarForm(false)}>
                Cancelar
              </button>
            </div>
          </form>
        </div>
      )}

      <div style={{ overflowX: 'auto' }}>
        <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', border: '1px solid #ddd' }}>
          <thead>
            <tr>
              <th style={{ padding: '10px' }}>Paciente</th>
              <th style={{ padding: '10px' }}>Especialidad</th>
              <th style={{ padding: '10px' }}>Médico</th>
              <th style={{ padding: '10px' }}>Fecha</th>
              <th style={{ padding: '10px' }}>Hora</th>
              <th style={{ padding: '10px' }}>Estado</th>
              <th style={{ padding: '10px' }}>Diagnóstico / Observación</th>
              <th style={{ padding: '10px', textAlign: 'center' }}>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {citas.map((c) => (
              <tr key={c.id} style={{ borderBottom: '1px solid #ddd' }}>
                <td style={{ padding: '10px' }}>
                  {c.paciente ? `${c.paciente.nombre} ${c.paciente.apellido}` : '-'}
                </td>
                <td style={{ padding: '10px' }}>{c.especialidad}</td>
                <td style={{ padding: '10px' }}>{c.medico}</td>
                <td style={{ padding: '10px' }}>{c.fecha}</td>
                <td style={{ padding: '10px' }}>{c.hora}</td>
                <td style={{ padding: '10px' }}>
                  <span
                    style={{
                      color: c.estado === 'CANCELADA' ? 'red' : c.estado === 'ATENDIDA' ? '#1976d2' : '#2e7d32',
                      fontWeight: 'bold',
                    }}
                  >
                    {c.estado}
                  </span>
                </td>
                <td style={{ padding: '10px' }}>{c.diagnostico || '-'}</td>
                <td style={{ padding: '10px', textAlign: 'center' }}>
                  {c.estado === 'PROGRAMADA' && (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '6px', alignItems: 'center' }}>
                      {puedeAtender && c.id && (
                        <form onSubmit={(e) => handleAtender(e, c.id)} style={{ display: 'flex', gap: '5px' }}>
                          <input
                            type="text"
                            placeholder="Diagnóstico..."
                            required
                            value={diagnosticos[c.id] || ''}
                            onChange={(e) => setDiagnosticos({ ...diagnosticos, [c.id!]: e.target.value })}
                            style={{ padding: '4px 6px', fontSize: '12px', borderRadius: '4px', border: '1px solid #ccc' }}
                          />
                          <button type="submit" className="btn-clinica" style={{ padding: '4px 10px', fontSize: '12px', border: 'none', borderRadius: '4px' }}>
                            Atender
                          </button>
                        </form>
                      )}
                      {puedeAgendar && (
                        <button
                          onClick={() => handleCancelar(c.id)}
                          style={{ background: 'none', border: 'none', color: 'red', fontSize: '13px', cursor: 'pointer', textDecoration: 'underline' }}
                        >
                          Cancelar cita
                        </button>
                      )}
                    </div>
                  )}
                </td>
              </tr>
            ))}
            {citas.length === 0 && (
              <tr>
                <td colSpan={8} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                  No hay citas registradas.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
