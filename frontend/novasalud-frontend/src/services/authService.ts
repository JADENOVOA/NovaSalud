import api from '../api/axiosConfig';
import type { AuthUser } from '../types/clinica';

export const authService = {
  login: async (username: string, password: string) =>
    (await api.post<AuthUser>('/auth/login', { username, password })).data,
};
