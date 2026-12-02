import React, { useEffect, useState } from 'react';
import { pacienteService } from '../services/pacienteService';
import { useAuth } from '../context/AuthContext';
import type { Paciente } from '../types/clinica';

export const Pacientes: React.FC = () => {
  const { hasRole } = useAuth();
  const puedeEditar = hasRole('ROLE_ADMIN', 'ROLE_RECEPCIONISTA');

  const [pacientes, setPacientes] = useState<Paciente[]>([]);
  const [filtro, setFiltro] = useState('');
  const [mostrarForm, setMostrarForm] = useState(false);
  const [form, setForm] = useState<Paciente>({ dni: '', nombre: '', apellido: '', telefono: '' });
  const [error, setError] = useState('');

  const cargarPacientes = async () => {
    try {
      setPacientes(await pacienteService.listar());
    } catch (err) {
      console.error('Error al listar pacientes:', err);
    }
  };

  useEffect(() => {
    cargarPacientes();
  }, []);

  const abrirNuevo = () => {
    setForm({ dni: '', nombre: '', apellido: '', telefono: '' });
    setError('');
    setMostrarForm(true);
  };

  const abrirEditar = (p: Paciente) => {
    setForm({ ...p });
    setError('');
    setMostrarForm(true);
  };

  const handleGuardar = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!/^\d{8}$/.test(form.dni)) {
      setError('El DNI debe tener exactamente 8 dígitos numéricos.');
      return;
    }
    try {
      if (form.id) {
        await pacienteService.actualizar(form.id, { dni: form.dni, nombre: form.nombre, apellido: form.apellido, telefono: form.telefono });
      } else {
        await pacienteService.crear({ dni: form.dni, nombre: form.nombre, apellido: form.apellido, telefono: form.telefono });
      }
      setMostrarForm(false);
      cargarPacientes();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al guardar el paciente. Verifique que el DNI no esté duplicado.');
    }
  };

  const filtrados = pacientes.filter(
    (p) =>
      p.dni.includes(filtro) ||
      `${p.nombre} ${p.apellido}`.toLowerCase().includes(filtro.toLowerCase())
  );

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px', flexWrap: 'wrap', gap: '10px' }}>
        <h2 style={{ color: '#2f7f7f', margin: 0 }}>Panel de Pacientes</h2>
        {puedeEditar && !mostrarForm && (
          <button
            onClick={abrirNuevo}
            className="btn-clinica"
            style={{ padding: '10px 18px', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}
          >
            + Registrar Paciente
          </button>
        )}
      </div>

      {mostrarForm && (
        <div style={{ background: 'white', padding: '25px', borderRadius: '6px', border: '1px solid #ddd', maxWidth: '520px', marginBottom: '25px' }}>
          <h4 style={{ color: '#2f7f7f', marginBottom: '15px' }}>
            {form.id ? 'Modificar Paciente' : 'Registrar Paciente'}
          </h4>
          {error && <div className="alert alert-danger py-2">{error}</div>}
          <form onSubmit={handleGuardar}>
            <div className="mb-3">
              <label className="form-label fw-bold">DNI:</label>
              <input
                type="text"
                maxLength={8}
                className="form-control"
                value={form.dni}
                onChange={(e) => setForm({ ...form, dni: e.target.value })}
                required
              />
            </div>
            <div className="mb-3">
              <label className="form-label fw-bold">Nombres:</label>
              <input
                type="text"
                className="form-control"
                value={form.nombre}
                onChange={(e) => setForm({ ...form, nombre: e.target.value })}
                required
              />
            </div>
            <div className="mb-3">
              <label className="form-label fw-bold">Apellidos:</label>
              <input
                type="text"
                className="form-control"
                value={form.apellido}
                onChange={(e) => setForm({ ...form, apellido: e.target.value })}
                required
              />
            </div>
            <div className="mb-3">
              <label className="form-label fw-bold">Teléfono:</label>
              <input
                type="text"
                className="form-control"
                value={form.telefono}
                onChange={(e) => setForm({ ...form, telefono: e.target.value })}
              />
            </div>
            <div className="d-flex gap-2">
              <button type="submit" className="btn-clinica" style={{ padding: '8px 18px', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}>
                Guardar Paciente
              </button>
              <button type="button" className="btn btn-secondary" onClick={() => setMostrarForm(false)}>
                Cancelar
              </button>
            </div>
          </form>
        </div>
      )}

      <div className="mb-3" style={{ maxWidth: '350px' }}>
        <input
          type="text"
          className="form-control"
          placeholder="Buscar por DNI o nombre..."
          value={filtro}
          onChange={(e) => setFiltro(e.target.value)}
        />
      </div>

      <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', border: '1px solid #ddd' }}>
        <thead>
          <tr>
            <th style={{ padding: '10px' }}>DNI</th>
            <th style={{ padding: '10px' }}>Nombres</th>
            <th style={{ padding: '10px' }}>Apellidos</th>
            <th style={{ padding: '10px' }}>Teléfono</th>
            {puedeEditar && <th style={{ padding: '10px', textAlign: 'center' }}>Acciones</th>}
          </tr>
        </thead>
        <tbody>
          {filtrados.map((p) => (
            <tr key={p.id} style={{ borderBottom: '1px solid #ddd' }}>
              <td style={{ padding: '10px' }}>{p.dni}</td>
              <td style={{ padding: '10px' }}>{p.nombre}</td>
              <td style={{ padding: '10px' }}>{p.apellido}</td>
              <td style={{ padding: '10px' }}>{p.telefono || '-'}</td>
              {puedeEditar && (
                <td style={{ padding: '10px', textAlign: 'center' }}>
                  <button
                    onClick={() => abrirEditar(p)}
                    style={{ background: 'none', border: 'none', color: '#2f7f7f', fontWeight: 'bold', cursor: 'pointer' }}
                  >
                    Editar
                  </button>
                </td>
              )}
            </tr>
          ))}
          {filtrados.length === 0 && (
            <tr>
              <td colSpan={puedeEditar ? 5 : 4} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                No hay pacientes registrados aún en el sistema.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};
