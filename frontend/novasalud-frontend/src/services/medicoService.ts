import api from '../api/axiosConfig';
import type { Medico } from '../types/clinica';

export interface MedicoRequest {
  nombre: string;
  tarifa: number;
  cupos: number;
  especialidadId: number;
}

export const medicoService = {
  listar: async () => (await api.get<Medico[]>('/medicos')).data,
  crear: async (request: MedicoRequest) => (await api.post<Medico>('/medicos', request)).data,
};
