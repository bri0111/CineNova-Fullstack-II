
import { api } from '../data/database';

// Configuracion de las entidades de CineNova
export const cineEntidades = {
  peliculas: '/api/peliculas',
  salas: '/api/salas',
  funciones: '/api/funciones',
  asientos: '/api/asientos',
  reservas: '/api/reservas',
  entradas: '/api/entradas',
  pagos: '/api/pagos',
  usuarios: '/api/admin/users',
};

// GET: listar registros
export async function listarCine(entidad) {
  return api(cineEntidades[entidad]);
}

// GET: obtener un registro
export async function obtenerCine(entidad, id) {
  if (entidad === 'usuarios') {
    const usuarios = await listarCine('usuarios');
    const usuario = usuarios.find(
      u => String(u.id) === String(id)
    );

    if (!usuario) {
      throw new Error('Usuario no encontrado');
    }

    return usuario;
  }

  return api(
    `${cineEntidades[entidad]}/${encodeURIComponent(id)}`
  );
}

// POST: crear registro
export async function crearCine(entidad, datos) {
  return api(cineEntidades[entidad], {
    method: 'POST',
    body: JSON.stringify(datos),
  });
}

// PUT / PATCH: actualizar registro
export async function actualizarCine(entidad, id, datos) {
  return api(
    `${cineEntidades[entidad]}/${encodeURIComponent(id)}`,
    {
      method: entidad === 'usuarios' ? 'PATCH' : 'PUT',
      body: JSON.stringify(datos),
    }
  );
}

// DELETE: eliminar registro
export async function eliminarCine(entidad, id) {
  return api(
    `${cineEntidades[entidad]}/${encodeURIComponent(id)}`,
    {
      method: 'DELETE',
    }
  );
}
