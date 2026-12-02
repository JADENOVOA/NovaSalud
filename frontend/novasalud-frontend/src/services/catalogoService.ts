import api from '../api/axiosConfig';
import type { Especialidad } from '../types/clinica';

export const catalogoService = {
  listarServicios: async () => (await api.get<Especialidad[]>('/servicios')).data,
  crearEspecialidad: async (nombre: string) => api.post('/especialidades', { nombre }),
  listarEspecialidades: async () => (await api.get<Especialidad[]>('/especialidades')).data,
};
