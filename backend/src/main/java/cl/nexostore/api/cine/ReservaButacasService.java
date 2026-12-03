
package cl.nexostore.api.cine;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReservaButacasService {

    private final FuncionRepository funciones;
    private final AsientoRepository asientos;
    private final ReservaRepository reservas;
    private final EntradaRepository entradas;

    public ReservaButacasService(
            FuncionRepository funciones,
            AsientoRepository asientos,
            ReservaRepository reservas,
            EntradaRepository entradas) {

        this.funciones = funciones;
        this.asientos = asientos;
        this.reservas = reservas;
        this.entradas = entradas;
    }

    @Transactional
    public Reserva reservar(
            SolicitudReserva solicitud,
            String usuarioId) {

        if (usuarioId == null || usuarioId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión");
        }

        Funcion funcion = funciones
                .bloquearFuncion(solicitud.funcionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Función no encontrada"));

        if (!funcion.activa) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La función no está activa");
        }

        List<String> ids = solicitud.asientosIds();

        if (ids == null || ids.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecciona al menos un asiento");
        }

        Set<String> seleccionados = new HashSet<>(ids);

        if (seleccionados.size() != ids.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hay asientos repetidos");
        }

        Set<String> ocupados = new HashSet<>();

        for (Entrada entrada :
                entradas.buscarPorFuncion(funcion.id)) {

            Reserva reservaExistente = reservas
                    .findById(entrada.reservaId)
                    .orElse(null);

            if (reservaExistente != null
                    && !"cancelada".equalsIgnoreCase(
                            reservaExistente.estado)
                    && !"cancelado".equalsIgnoreCase(
                            entrada.estado)) {

                ocupados.add(entrada.asientoId);
            }
        }

        for (String asientoId : ids) {

            Asiento asiento = asientos.findById(asientoId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "El asiento no existe: " + asientoId));

            if (!asiento.activo ||
                    !funcion.salaId.equals(asiento.salaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El asiento no pertenece a la sala");
            }

            if (ocupados.contains(asientoId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El asiento ya está reservado");
            }
        }

        Reserva nueva = new Reserva();
        nueva.id = "RES-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();

        nueva.funcionId = funcion.id;
        nueva.usuarioId = usuarioId;
        nueva.cantidadEntradas = ids.size();
        nueva.total = funcion.precio * ids.size();
        nueva.estado = "pendiente";

        reservas.save(nueva);

        for (String asientoId : ids) {

            Entrada entrada = new Entrada();
            entrada.id = "ENT-" + UUID.randomUUID()
                    .toString().substring(0, 8).toUpperCase();

            entrada.reservaId = nueva.id;
            entrada.asientoId = asientoId;
            entrada.precio = funcion.precio;
            entrada.estado = "reservada";
            entrada.utilizada = false;

            entradas.save(entrada);
        }

        return nueva;
    }
}
