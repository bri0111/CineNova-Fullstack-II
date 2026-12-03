
const nombresAfiches = {
    CIN001: 'avengers-endgame',
    CIN002: 'avengers-doomsday',
    CIN003: 'spiderman-no-way-home',
    CIN004: 'avengers-infinity-war',
    CIN005: 'suzume',
    CIN006: 'your-name',
    CIN007: 'demon-slayer',
    CIN008: 'chihiro',
    CIN009: 'interstellar',
    CIN010: 'castillo-ambulante',
    CIN011: 'jujutsu-kaisen-0',
    CIN012: 'la-llegada'
};

const extensiones = ['jpg', 'jpeg', 'png', 'webp'];

export function obtenerAfiche(producto) {
    const nombre = nombresAfiches[producto.id];

    if (nombre) {
        return `/art/${nombre}.jpg`;
    }

    if (producto.art) {
        return producto.art.includes('.')
            ? `/art/${producto.art}`
            : `/art/${producto.art}.svg`;
    }

    return '/art/controller.svg';
}

export function intentarOtroFormato(evento, producto) {
    const imagen = evento.currentTarget;
    const nombre = nombresAfiches[producto.id];

    if (!nombre) return;

    const intento = Number(imagen.dataset.intento || 0) + 1;
    imagen.dataset.intento = String(intento);

    if (intento < extensiones.length) {
        imagen.src = '/art/' + nombre + '.' + extensiones[intento];
    } else {
        imagen.onerror = null;
        imagen.src = '/art/' + (producto.art || 'controller') + '.svg';
    }
}
