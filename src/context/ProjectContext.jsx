import React, { createContext, useContext, useState, useEffect } from 'react';
import { INITIAL_PROJECTS, INITIAL_RESOURCES } from '../services/mockData';

const ProjectContext = createContext();

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

// Convierte el rol del Backend (ej. ROLE_ADMIN) al formato que espera App.jsx ('admin')
const mapBackendRole = (backendRole) => {
  if (!backendRole) return 'cliente';
  const r = String(backendRole).toUpperCase();
  if (r.includes('ADMIN')) return 'admin';
  if (r.includes('JEFE') || r.includes('CAPATAZ')) return 'jefe';
  if (r.includes('INGENIERO')) return 'ingeniero';
  return 'cliente';
};

export const ProjectProvider = ({ children }) => {
  const [projects, setProjects] = useState(INITIAL_PROJECTS);
  const [resources, setResources] = useState(INITIAL_RESOURCES);

  // Lee el usuario guardado en localStorage al cargar o presionar F5
  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem('user');
    return savedUser ? JSON.parse(savedUser) : null;
  });

  // Carga proyectos y recursos reales desde el API Gateway cuando hay sesión activa
  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!user || !token) return;

    const headers = {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    };

    fetch(`${API_URL}/api/proyectos`, { headers })
      .then(res => (res.ok ? res.json() : null))
      .then(data => {
        if (Array.isArray(data) && data.length > 0) setProjects(data);
      })
      .catch(err => console.error('Error cargando proyectos:', err));

    fetch(`${API_URL}/api/recursos`, { headers })
      .then(res => (res.ok ? res.json() : null))
      .then(data => {
        if (Array.isArray(data) && data.length > 0) setResources(data);
      })
      .catch(err => console.error('Error cargando recursos:', err));
  }, [user]);

  // Inicio de sesión real contra el API Gateway (puerto 8080)
  const login = async (email, password) => {
    try {
      const response = await fetch(`${API_URL}/api/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: email.trim(), password })
      });

      if (!response.ok) {
        return { success: false, message: 'Correo o contraseña incorrectos.' };
      }

      const data = await response.json();
      const userData = data.user || data;

      const normalizedUser = {
        id: userData.id,
        name: userData.name || userData.nombre || email.split('@')[0],
        email: userData.email || email,
        role: mapBackendRole(userData.role || userData.rol)
      };

      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(normalizedUser));
      setUser(normalizedUser);

      return { success: true };
    } catch (error) {
      console.error('Error de conexión con el Gateway:', error);
      return { success: false, message: 'No se pudo conectar con el servidor (Puerto 8080).' };
    }
  };

  // Cierre de sesión limpiando localStorage
  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  const addProgress = async (projectId, progressValue) => {
    const token = localStorage.getItem('token');
    const targetProject = projects.find(p => p.id === projectId);
    if (!targetProject) return { success: false, message: 'Proyecto no encontrado' };

    if (targetProject.progress + progressValue > 100) {
      return {
        success: false,
        message: `El avance total no puede superar el 100%. Avance actual: ${targetProject.progress}%`
      };
    }

    try {
      const response = await fetch(`${API_URL}/api/proyectos/${projectId}/avance`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ avance: progressValue, progress: progressValue })
      });

      if (response.ok) {
        const updatedProjects = projects.map(p =>
          p.id === projectId ? { ...p, progress: p.progress + progressValue } : p
        );
        setProjects(updatedProjects);
        return {
          success: true,
          message: `Avance registrado. El nuevo avance es ${targetProject.progress + progressValue}%.`
        };
      }
    } catch (err) {
      console.error(err);
    }

    return { success: false, message: 'No se pudo registrar el avance en el servidor.' };
  };

  return (
    <ProjectContext.Provider value={{ projects, resources, user, login, logout, addProgress }}>
      {children}
    </ProjectContext.Provider>
  );
};

export const useProjects = () => useContext(ProjectContext);