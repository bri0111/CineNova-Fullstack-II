
package cl.nexostore.api.cine;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagoSimuladoService {

    private final PagoRepository pagos;
    private final ReservaRepository reservas;
    private final FuncionRepository funciones;

    public PagoSimuladoService(
            PagoRepository pagos,
            ReservaRepository reservas,
            FuncionRepository funciones) {
        this.pagos = pagos;
        this.reservas = reservas;
        this.funciones = funciones;
    }

    @Transactional
    public Pago procesar(
            String reservaId,
            String usuarioId,
            String metodo,
            boolean simularRechazo) {

        if (usuarioId == null || usuarioId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión");
        }

        if (!Set.of("transferencia", "tarjeta-demo")
                .contains(metodo)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Método de pago no válido");
        }

        Reserva consulta = reservas.findById(reservaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reserva no encontrada"));

        // Bloqueamos la función para coordinar
        // operaciones concurrentes en esta demo.
        funciones.bloquearFuncion(consulta.funcionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Función no encontrada"));

        Reserva reserva = reservas.findById(reservaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reserva no encontrada"));

        if (!usuarioId.equals(reserva.usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Esta reserva pertenece a otro usuario");
        }

        if (!"pendiente".equalsIgnoreCase(reserva.estado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La reserva ya fue procesada");
        }

        List<Pago> existentes = pagos.findAll();

        boolean aprobado = existentes.stream().anyMatch(p ->
                reservaId.equals(p.reservaId)
                && "aprobado".equalsIgnoreCase(p.estado));

        if (aprobado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta reserva ya tiene un pago aprobado");
        }

        Pago pago = new Pago();
        pago.id = "PAG-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();
        pago.reservaId = reserva.id;
        pago.monto = reserva.total;
        pago.metodoPago = metodo;
        pago.estado = simularRechazo ? "rechazado" : "aprobado";
        pago.referencia = "DEMO-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();

        pagos.save(pago);

        if (!simularRechazo) {
            reserva.estado = "pagada";
            reservas.save(reserva);
        }

        return pago;
    }
}
