export interface AuthUser {
  token: string;
  username: string;
  rol: 'ROLE_ADMIN' | 'ROLE_RECEPCIONISTA' | 'ROLE_MEDICO' | string;
}

export interface Paciente {
  id?: number;
  dni: string;
  nombre: string;
  apellido: string;
  telefono: string;
  correo?: string;
}

export interface Especialidad {
  id?: number;
  nombre: string;
}

export interface Medico {
  id?: number;
  nombre?: string;
  nombreCompleto?: string;
  username?: string;
  especialidad?: string | Especialidad;
  especialidadId?: number;
  tarifa?: number;
  cupos?: number;
}

export interface Cita {
  id?: number;
  paciente: Paciente;
  especialidad: string;
  medico: string;
  fecha: string;
  hora: string;
  estado: 'PROGRAMADA' | 'ATENDIDA' | 'CANCELADA' | string;
  diagnostico?: string;
}

export interface MedicamentoInsumo {
  id?: number;
  codigo: string;
  nombre: string;
  categoria: string;
  stockActual: number;
  stockMinimo: number;
  unidadMedida: string;
}

export interface UsuarioSistema {
  id?: number;
  username: string;
  nombreCompleto: string;
  rol: string;
  activo?: boolean;
}
