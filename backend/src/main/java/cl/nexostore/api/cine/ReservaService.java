
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReservaService {

    private final ReservaRepository repository;
    private final FuncionRepository funcionRepository;

    public ReservaService(
            ReservaRepository repository,
            FuncionRepository funcionRepository) {
        this.repository = repository;
        this.funcionRepository = funcionRepository;
    }

    public List<Reserva> listar() {
        return repository.findAll();
    }

    public Reserva obtener(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    public Reserva crear(Reserva reserva) {
        if (repository.existsById(reserva.id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La reserva ya existe");
        }

        validarFuncion(reserva.funcionId);
        return repository.save(reserva);
    }

    public Reserva actualizar(String id, Reserva datos) {
        Reserva actual = obtener(id);

        validarFuncion(datos.funcionId);

        actual.funcionId = datos.funcionId;
        actual.usuarioId = datos.usuarioId;
        actual.cantidadEntradas = datos.cantidadEntradas;
        actual.total = datos.total;
        actual.estado = datos.estado;

        return repository.save(actual);
    }

    public void eliminar(String id) {
        Reserva reserva = obtener(id);
        repository.delete(reserva);
    }

    private void validarFuncion(String funcionId) {
        if (funcionId == null ||
                !funcionRepository.existsById(funcionId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La funcion indicada no existe");
        }
    }
}
