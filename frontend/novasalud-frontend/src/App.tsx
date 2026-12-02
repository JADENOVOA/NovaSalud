import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Layout } from './components/Layout';
import { Login } from './pages/Login';
import { Dashboard } from './pages/Dashboard';
import { Pacientes } from './pages/Pacientes';
import { Citas } from './pages/Citas';
import { Medicos } from './pages/Medicos';
import { Servicios } from './pages/Servicios';
import { Inventario } from './pages/Inventario';
import { Reportes } from './pages/Reportes';
import { Seguimiento } from './pages/Seguimiento';
import { Usuarios } from './pages/Usuarios';

const PrivateRoute: React.FC<{ children: React.ReactNode; rolesPermitidos?: string[] }> = ({ children, rolesPermitidos }) => {
  const { user, hasRole } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (rolesPermitidos && !hasRole(...rolesPermitidos)) return <Navigate to="/dashboard?forbidden=true" replace />;
  return <Layout>{children}</Layout>;
};

const ADMIN = ['ROLE_ADMIN'];
const CLINICOS = ['ROLE_ADMIN', 'ROLE_RECEPCIONISTA', 'ROLE_MEDICO'];
const ADMIN_MEDICO = ['ROLE_ADMIN', 'ROLE_MEDICO'];

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/dashboard" element={<PrivateRoute><Dashboard /></PrivateRoute>} />
          <Route path="/pacientes" element={<PrivateRoute rolesPermitidos={CLINICOS}><Pacientes /></PrivateRoute>} />
          <Route path="/citas" element={<PrivateRoute rolesPermitidos={CLINICOS}><Citas /></PrivateRoute>} />
          <Route path="/medicos" element={<PrivateRoute rolesPermitidos={CLINICOS}><Medicos /></PrivateRoute>} />
          <Route path="/servicios" element={<PrivateRoute rolesPermitidos={CLINICOS}><Servicios /></PrivateRoute>} />
          <Route path="/inventario" element={<PrivateRoute rolesPermitidos={ADMIN}><Inventario /></PrivateRoute>} />
          <Route path="/reportes" element={<PrivateRoute rolesPermitidos={ADMIN}><Reportes /></PrivateRoute>} />
          <Route path="/seguimiento" element={<PrivateRoute rolesPermitidos={ADMIN_MEDICO}><Seguimiento /></PrivateRoute>} />
          <Route path="/usuarios" element={<PrivateRoute rolesPermitidos={ADMIN}><Usuarios /></PrivateRoute>} />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
