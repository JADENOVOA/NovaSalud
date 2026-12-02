import api from '../api/axiosConfig';
import type { UsuarioSistema } from '../types/clinica';

export const usuarioService = {
  listar: async () => (await api.get<UsuarioSistema[]>('/usuarios')).data,
  crear: async (usuario: Pick<UsuarioSistema, 'username' | 'nombreCompleto' | 'rol'> & { password: string }) => api.post('/usuarios', usuario),
};
