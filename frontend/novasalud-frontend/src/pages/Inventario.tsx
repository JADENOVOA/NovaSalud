import React, { useEffect, useState } from 'react';
import api from '../api/axiosConfig';
import { useAuth } from '../context/AuthContext';
import type { MedicamentoInsumo } from '../types/clinica';

export const Inventario: React.FC = () => {
  const { hasRole } = useAuth();
  const puedeGestionar = hasRole('ROLE_ADMIN', 'ROLE_RECEPCIONISTA');

  const [insumos, setInsumos] = useState<MedicamentoInsumo[]>([]);
  const [mostrarForm, setMostrarForm] = useState(false);
  const [form, setForm] = useState<MedicamentoInsumo>({
    codigo: '',
    nombre: '',
    categoria: 'Medicamento',
    stockActual: 0,
    stockMinimo: 5,
    unidadMedida: 'Unidad',
  });

  const cargarInventario = async () => {
    try {
      const { data } = await api.get('/inventario');
      setInsumos(data || []);
    } catch (err) {
      console.error('Error al cargar inventario:', err);
    }
  };

  useEffect(() => {
    cargarInventario();
  }, []);

  const handleGuardar = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (form.id) {
        await api.put(`/inventario/${form.id}/stock`, { stock: form.stockActual });
      } else {
        await api.post('/inventario', { nombre: form.nombre, categoria: form.categoria, stock: form.stockActual, stockMinimo: form.stockMinimo });
      }
      setMostrarForm(false);
      setForm({ codigo: '', nombre: '', categoria: 'Medicamento', stockActual: 0, stockMinimo: 5, unidadMedida: 'Unidad' });
      cargarInventario();
    } catch {
      alert('Error al guardar el producto en inventario.');
    }
  };

  const abrirEditar = (item: MedicamentoInsumo) => {
    setForm({ ...item });
    setMostrarForm(true);
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h2 style={{ color: '#2f7f7f', margin: 0 }}>Inventario de Medicamentos e Insumos</h2>
        {puedeGestionar && !mostrarForm && (
          <button
            onClick={() => setMostrarForm(true)}
            className="btn-clinica"
            style={{ padding: '10px 18px', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}
          >
            + Registrar Insumo
          </button>
        )}
      </div>

      {mostrarForm && (
        <div style={{ background: 'white', padding: '20px', borderRadius: '6px', border: '1px solid #ddd', maxWidth: '580px', marginBottom: '25px' }}>
          <h4 style={{ color: '#2f7f7f', marginBottom: '15px' }}>{form.id ? 'Actualizar stock del insumo' : 'Registrar nuevo insumo'}</h4>
          <form onSubmit={handleGuardar}>
            {!form.id && <>
              <div className="mb-3">
                <label className="form-label fw-bold">Nombre:</label>
                <input type="text" className="form-control" value={form.nombre} onChange={(e) => setForm({ ...form, nombre: e.target.value })} required />
              </div>
              <div className="mb-3">
                <label className="form-label fw-bold">Categoría:</label>
                <select className="form-select" value={form.categoria} onChange={(e) => setForm({ ...form, categoria: e.target.value })}>
                  <option value="Medicamento">Medicamento</option>
                  <option value="Insumo Médico">Insumo Médico</option>
                  <option value="Material Quirúrgico">Material Quirúrgico</option>
                </select>
              </div>
              <div className="mb-3">
                <label className="form-label fw-bold">Stock mínimo de alerta:</label>
                <input type="number" min={1} className="form-control" value={form.stockMinimo} onChange={(e) => setForm({ ...form, stockMinimo: Number(e.target.value) })} required />
              </div>
            </>}
            <div className="mb-3">
              <label className="form-label fw-bold">{form.id ? 'Nuevo stock disponible:' : 'Stock inicial:'}</label>
              <input type="number" min={0} className="form-control" value={form.stockActual} onChange={(e) => setForm({ ...form, stockActual: Number(e.target.value) })} required />
            </div>
            <div className="d-flex gap-2">
              <button type="submit" className="btn-clinica" style={{ padding: '8px 18px', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}>
                Guardar
              </button>
              <button type="button" className="btn btn-secondary" onClick={() => setMostrarForm(false)}>
                Cancelar
              </button>
            </div>
          </form>
        </div>
      )}

      <table className="table-clinica" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', border: '1px solid #ddd' }}>
        <thead>
          <tr>
            <th style={{ padding: '10px' }}>Código</th>
            <th style={{ padding: '10px' }}>Nombre</th>
            <th style={{ padding: '10px' }}>Categoría</th>
            <th style={{ padding: '10px' }}>Stock Actual</th>
            <th style={{ padding: '10px' }}>Estado</th>
            {puedeGestionar && <th style={{ padding: '10px', textAlign: 'center' }}>Acciones</th>}
          </tr>
        </thead>
        <tbody>
          {insumos.map((item: any) => {
            const stock = item.stock ?? item.stockActual ?? 0;
            const minimo = item.stockMinimo ?? item.stock_minimo ?? 5;
            const codigo = item.codigo || `INS-${String(item.id).padStart(3, '0')}`;
            const stockBajo = stock <= minimo;
            return (
              <tr key={item.id} style={{ borderBottom: '1px solid #ddd' }}>
                <td style={{ padding: '10px' }}>{codigo}</td>
                <td style={{ padding: '10px' }}>{item.nombre}</td>
                <td style={{ padding: '10px' }}>{item.categoria}</td>
                <td style={{ padding: '10px', fontWeight: 'bold' }}>{stock}</td>
                <td style={{ padding: '10px' }}>
                  <span style={{ color: stockBajo ? '#d32f2f' : '#2e7d32', fontWeight: 'bold' }}>
                    {stockBajo ? 'Stock Bajo' : 'Disponible'}
                  </span>
                </td>
                {puedeGestionar && (
                  <td style={{ padding: '10px', textAlign: 'center' }}>
                    <button
                      onClick={() => abrirEditar({ ...item, codigo, stockActual: stock, stockMinimo: minimo })}
                      style={{ background: 'none', border: 'none', color: '#2f7f7f', fontWeight: 'bold', cursor: 'pointer' }}
                    >
                      Actualizar
                    </button>
                  </td>
                )}
              </tr>
            );
          })}
          {insumos.length === 0 && (
            <tr>
              <td colSpan={puedeGestionar ? 6 : 5} style={{ textAlign: 'center', color: '#777', padding: '20px' }}>
                No hay medicamentos ni insumos registrados.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};