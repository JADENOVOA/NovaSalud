import api from '../api/axiosConfig';
import type { Paciente } from '../types/clinica';

export type PacienteRequest = Omit<Paciente, 'id'>;
export const pacienteService = {
  listar: async () => (await api.get<Paciente[]>('/pacientes')).data,
  crear: async (request: PacienteRequest) => (await api.post<Paciente>('/pacientes', request)).data,
  actualizar: async (id: number, request: PacienteRequest) => (await api.put<Paciente>(`/pacientes/${id}`, request)).data,
};
