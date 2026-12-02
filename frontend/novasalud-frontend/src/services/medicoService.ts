import api from '../api/axiosConfig';
import type { Medico } from '../types/clinica';

export const medicoService = { listar: async () => (await api.get<Medico[]>('/medicos')).data };
