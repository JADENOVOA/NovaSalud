import api from '../api/axiosConfig';
import type { MedicamentoInsumo } from '../types/clinica';

interface InventarioResponse { id: number; nombre: string; categoria: string; descripcion?: string; stock: number; stockMinimo: number; }

export const inventarioService = {
  listar: async () => {
    const { data } = await api.get<InventarioResponse[]>('/inventario');
    return data.map(item => ({ ...item, codigo: `INS-${String(item.id).padStart(3, '0')}`, stockActual: item.stock, unidadMedida: 'Unidad' })) as MedicamentoInsumo[];
  },
  crear: async (item: { nombre: string; categoria: string; stock: number; stockMinimo: number }) => api.post('/inventario', item),
  actualizarStock: async (id: number, stock: number) => api.put(`/inventario/${id}/stock`, { stock }),
};
