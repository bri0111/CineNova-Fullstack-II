
import React, {useEffect, useState} from 'react';
import {Armchair, RefreshCw} from 'lucide-react';
import {api, money} from '../data/database';

export default function MapaButacas({funcionId, onSeleccionar}) {
    const [asientos, setAsientos] = useState([]);
    const [seleccionados, setSeleccionados] = useState([]);
    const [cargando, setCargando] = useState(true);
    const [error, setError] = useState('');

    const cargarAsientos = async () => {
        setCargando(true);
        setError('');

        try {
            const datos = await api(
                `/api/disponibilidad/${encodeURIComponent(funcionId)}`
            );
            setAsientos(datos);
            setSeleccionados([]);
            onSeleccionar?.([]);
        } catch (err) {
            setError(err.message || 'No se pudieron cargar los asientos');
        } finally {
            setCargando(false);
        }
    };

    useEffect(() => {
        if (funcionId) cargarAsientos();
    }, [funcionId]);

    const alternarAsiento = (asiento) => {
        if (asiento.ocupada) return;

        const nuevos = seleccionados.includes(asiento.id)
            ? seleccionados.filter(id => id !== asiento.id)
            : [...seleccionados, asiento.id];

        setSeleccionados(nuevos);
        onSeleccionar?.(nuevos);
    };

    return (
        <div className="surface-panel p-4">
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h3 className="m-0">Selecciona tus asientos</h3>

                <button
                    type="button"
                    className="btn btn-outline-primary btn-sm"
                    onClick={cargarAsientos}
                    disabled={cargando}
                >
                    <RefreshCw size={16}/> Actualizar
                </button>
            </div>

            <div
                className="text-center rounded p-3 mb-4"
                style={{
                    background: 'linear-gradient(90deg, #132b56, #2563eb, #132b56)',
                    color: '#ffffff',
                    letterSpacing: '3px'
                }}
            >
                PANTALLA
            </div>

            {cargando && <p>Cargando asientos...</p>}

            {error && (
                <div className="alert alert-danger">{error}</div>
            )}

            {!cargando && !error && (
                <div className="d-flex flex-wrap justify-content-center gap-3">
                    {asientos.map(asiento => {
                        const seleccionado = seleccionados.includes(asiento.id);
                        const ocupado = asiento.ocupada;

                        return (
                            <button
                                key={asiento.id}
                                type="button"
                                disabled={ocupado}
                                onClick={() => alternarAsiento(asiento)}
                                aria-pressed={seleccionado}
                                className="d-flex flex-column align-items-center gap-1"
                                style={{
                                    padding: '12px',
                                    minWidth: '76px',
                                    borderRadius: '12px',
                                    border: seleccionado
                                        ? '2px solid #22c55e'
                                        : '2px solid #2563eb',
                                    background: ocupado
                                        ? '#475569'
                                        : seleccionado
                                            ? '#14532d'
                                            : '#172554',
                                    color: '#ffffff',
                                    cursor: ocupado ? 'not-allowed' : 'pointer',
                                    opacity: ocupado ? 0.55 : 1
                                }}
                            >
                                <Armchair size={29}/>
                                <strong>{asiento.fila}{asiento.numero}</strong>
                                <small>
                                    {ocupado
                                        ? 'Ocupado'
                                        : seleccionado
                                            ? 'Elegido'
                                            : 'Libre'}
                                </small>
                            </button>
                        );
                    })}
                </div>
            )}

            <div className="d-flex justify-content-center flex-wrap gap-4 mt-4">
                <span>🔵 Disponible</span>
                <span>🟢 Seleccionado</span>
                <span>⚫ Ocupado</span>
            </div>

            <p className="text-center mt-4 mb-0">
                <strong>{seleccionados.length}</strong> asiento(s) seleccionado(s)
            </p>
        </div>
    );
}
