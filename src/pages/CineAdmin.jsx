
import React, { useEffect, useState } from 'react';
import {
  cineEntidades,
  listarCine,
  crearCine,
  actualizarCine,
  eliminarCine
} from '../services/cineApi';

const campos = {
  
peliculas: [
  ['id', 'ID'],
  ['titulo', 'Título'],
  ['genero', 'Género'],
  ['duracionMinutos', 'Duración (minutos)', 'number'],
  ['sinopsis', 'Sinopsis'],
  ['precioEntrada', 'Precio entrada (CLP)', 'number'],
  ['afiche', 'Nombre del afiche'],
  ['disponible', 'Disponible', 'checkbox']
],

  salas: [
    ['id', 'ID'], ['nombre', 'Nombre'],
    ['capacidad', 'Capacidad', 'number'],
    ['tipo', 'Tipo'], ['activa', 'Activa', 'checkbox']
  ],
  funciones: [
    ['id', 'ID'], ['peliculaId', 'ID película'],
    ['salaId', 'ID sala'], ['fecha', 'Fecha'],
    ['hora', 'Hora'], ['precio', 'Precio', 'number'],
    ['activa', 'Activa', 'checkbox']
  ],
  asientos: [
    ['id', 'ID'], ['salaId', 'ID sala'],
    ['fila', 'Fila'], ['numero', 'Número', 'number'],
    ['tipo', 'Tipo'], ['activo', 'Activo', 'checkbox']
  ],
  reservas: [
    ['id', 'ID'], ['funcionId', 'ID función'],
    ['usuarioId', 'ID usuario'],
    ['cantidadEntradas', 'Cantidad', 'number'],
    ['total', 'Total', 'number'], ['estado', 'Estado']
  ],
  entradas: [
    ['id', 'ID'], ['reservaId', 'ID reserva'],
    ['asientoId', 'ID asiento'], ['precio', 'Precio', 'number'],
    ['estado', 'Estado'], ['utilizada', 'Utilizada', 'checkbox']
  ],
  pagos: [
    ['id', 'ID'], ['reservaId', 'ID reserva'],
    ['monto', 'Monto', 'number'],
    ['metodoPago', 'Método de pago'],
    ['estado', 'Estado'], ['referencia', 'Referencia']
  ],
  usuarios: [
    ['name', 'Nombre'], ['email', 'Correo'],
    ['password', 'Contraseña'],
    ['role', 'Rol'], ['active', 'Activo', 'checkbox']
  ]
};

const crearFormulario = entidad =>
  Object.fromEntries(
    campos[entidad].map(([key, , tipo]) => [
      key,
      tipo === 'checkbox' ? true : tipo === 'number' ? 0 : ''
    ])
  );

export default function CineAdmin() {
  const [entidad, setEntidad] = useState('peliculas');
  const [registros, setRegistros] = useState([]);
  const [form, setForm] = useState(() => crearFormulario('peliculas'));
  const [editando, setEditando] = useState(null);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [cargando, setCargando] = useState(false);

  async function cargar() {
    setCargando(true);
    try {
      const datos = await listarCine(entidad);
      setRegistros(Array.isArray(datos) ? datos : []);
      setError('');
    } catch (err) {
      setError(err.message);
    } finally {
      setCargando(false);
    }
  }

  useEffect(() => {
    cargar();
  }, [entidad]);

  function cambiarEntidad(nombre) {
    setEntidad(nombre);
    setForm(crearFormulario(nombre));
    setEditando(null);
    setMensaje('');
    setError('');
    setRegistros([]);
  }

  function editar(registro) {
    setEditando(registro.id);
    setForm({ ...registro, password: '' });
    setMensaje('');
    setError('');
  }

  function cancelar() {
    setEditando(null);
    setForm(crearFormulario(entidad));
  }

  async function guardar(e) {
    e.preventDefault();
    setCargando(true);
    setError('');
    setMensaje('');

    try {
      const datos = { ...form };

      if (entidad === 'usuarios') {
        if (editando !== null) {
          delete datos.password;
          delete datos.email;
        } else {
          delete datos.active;
        }
      }

      if (editando !== null) {
        await actualizarCine(entidad, editando, datos);
        setMensaje('Registro actualizado correctamente.');
      } else {
        await crearCine(entidad, datos);
        setMensaje('Registro creado correctamente.');
      }

      cancelar();
      await cargar();
    } catch (err) {
      setError(err.message);
    } finally {
      setCargando(false);
    }
  }

  async function eliminar(registro) {
    if (!window.confirm(`¿Eliminar el registro ${registro.id}?`)) return;

    setError('');
    setMensaje('');

    try {
      await eliminarCine(entidad, registro.id);
      setMensaje('Registro eliminado correctamente.');
      await cargar();
    } catch (err) {
      setError(err.message);
    }
  }

  const columnas = campos[entidad].filter(
    ([key]) => key !== 'password'
  );

  return (
    <div className="container-fluid py-4">
      <h2 className="mb-2">🎬 Administración CineNova</h2>
      <p className="text-secondary">
        Gestiona las ocho entidades del sistema de cine.
      </p>

      <div className="d-flex flex-wrap gap-2 mb-4">
        {Object.keys(cineEntidades).map(nombre => (
          <button
            key={nombre}
            type="button"
            className={
              entidad === nombre
                ? 'btn btn-danger'
                : 'btn btn-outline-light'
            }
            onClick={() => cambiarEntidad(nombre)}
          >
            {nombre.charAt(0).toUpperCase() + nombre.slice(1)}
          </button>
        ))}
      </div>

      {error && (
        <div className="alert alert-danger">{error}</div>
      )}

      {mensaje && (
        <div className="alert alert-success">{mensaje}</div>
      )}

      <form className="surface-panel mb-4" onSubmit={guardar}>
        <h4 className="mb-3">
          {editando !== null ? 'Editar registro' : 'Crear registro'}
        </h4>

        <div className="row g-3">
          {campos[entidad]
            .filter(([key]) =>
              editando === null ||
              (key !== 'id' && key !== 'password')
            )
            .map(([key, label, tipo]) => (
              <div className="col-md-4" key={key}>
                <label className="form-label">{label}</label>

                {tipo === 'checkbox' ? (
                  <div>
                    <input
                      type="checkbox"
                      checked={Boolean(form[key])}
                      onChange={e =>
                        setForm({
                          ...form,
                          [key]: e.target.checked
                        })
                      }
                    />
                  </div>
                ) : (
                  <input
                    className="form-control"
                    type={
                      tipo === 'number'
                        ? 'number'
                        : key === 'password'
                        ? 'password'
                        : 'text'
                    }
                    required={key !== 'referencia'}
                    value={form[key] ?? ''}
                    onChange={e =>
                      setForm({
                        ...form,
                        [key]: tipo === 'number'
                          ? Number(e.target.value)
                          : e.target.value
                      })
                    }
                  />
                )}
              </div>
            ))}
        </div>

        <div className="d-flex gap-2 mt-4">
          <button className="btn btn-danger" disabled={cargando}>
            {editando !== null ? 'Guardar cambios' : 'Crear'}
          </button>

          {editando !== null && (
            <button
              type="button"
              className="btn btn-outline-light"
              onClick={cancelar}
            >
              Cancelar
            </button>
          )}
        </div>
      </form>

      <div className="surface-panel table-responsive">
        <h4 className="mb-3">
          Registros de {entidad}
        </h4>

        {cargando && <p>Cargando...</p>}

        <table className="table table-dark table-striped align-middle">
          <thead>
            <tr>
              {columnas.map(([key, label]) => (
                <th key={key}>{label}</th>
              ))}
              <th>Acciones</th>
            </tr>
          </thead>

          <tbody>
            {registros.map(registro => (
              <tr key={registro.id}>
                {columnas.map(([key]) => (
                  <td key={key}>
                    {typeof registro[key] === 'boolean'
                      ? registro[key] ? 'Sí' : 'No'
                      : String(registro[key] ?? '')}
                  </td>
                ))}

                <td>
                  <div className="d-flex gap-2">
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-warning"
                      onClick={() => editar(registro)}
                    >
                      Editar
                    </button>

                    <button
                      type="button"
                      className="btn btn-sm btn-outline-danger"
                      onClick={() => eliminar(registro)}
                    >
                      Eliminar
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {!cargando && registros.length === 0 && (
          <p className="text-secondary">
            No hay registros disponibles.
          </p>
        )}
      </div>
    </div>
  );
}
