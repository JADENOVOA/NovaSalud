import api from '../api/axiosConfig';
import type { Cita } from '../types/clinica';

export interface CitaRequest { pacienteId: number; medicoId: number; especialidadId: number; fecha: string; hora: string; }
export const citaService = {
  listar: async () => (await api.get<Cita[]>('/citas')).data,
  crear: async (request: CitaRequest) => (await api.post<Cita>('/citas', request)).data,
  cancelar: async (id: number) => api.put(`/citas/${id}/cancelar`),
  atender: async (id: number, diagnostico: string) => api.put(`/citas/${id}/atender`, { diagnostico }),
};
