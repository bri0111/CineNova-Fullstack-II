
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagoService {

    private final PagoRepository repository;
    private final ReservaRepository reservaRepository;

    public PagoService(
            PagoRepository repository,
            ReservaRepository reservaRepository) {
        this.repository = repository;
        this.reservaRepository = reservaRepository;
    }

    public List<Pago> listar() {
        return repository.findAll();
    }

    public Pago obtener(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pago no encontrado"));
    }

    public Pago crear(Pago pago) {
        if (repository.existsById(pago.id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El pago ya existe");
        }

        validarReserva(pago.reservaId);
        return repository.save(pago);
    }

    public Pago actualizar(String id, Pago datos) {
        Pago actual = obtener(id);

        validarReserva(datos.reservaId);

        actual.reservaId = datos.reservaId;
        actual.monto = datos.monto;
        actual.metodoPago = datos.metodoPago;
        actual.estado = datos.estado;
        actual.referencia = datos.referencia;

        return repository.save(actual);
    }

    public void eliminar(String id) {
        Pago pago = obtener(id);
        repository.delete(pago);
    }

    private void validarReserva(String reservaId) {
        if (reservaId == null ||
                !reservaRepository.existsById(reservaId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La reserva indicada no existe");
        }
    }
}
