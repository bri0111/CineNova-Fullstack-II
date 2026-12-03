
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EntradaService {

    private final FuncionRepository funcionRepository;
    private final EntradaRepository repository;
    private final ReservaRepository reservaRepository;
    private final AsientoRepository asientoRepository;

    public EntradaService(
        EntradaRepository repository,
        ReservaRepository reservaRepository,
        AsientoRepository asientoRepository,
        FuncionRepository funcionRepository) {

    this.repository = repository;
    this.reservaRepository = reservaRepository;
    this.asientoRepository = asientoRepository;
    this.funcionRepository = funcionRepository;
}

    public List<Entrada> listar() {
        return repository.findAll();
    }

    public Entrada obtener(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Entrada no encontrada"));
    }

    public Entrada crear(Entrada entrada) {
        if (repository.existsById(entrada.id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La entrada ya existe");
        }

        validarReferencias(entrada);
        return repository.save(entrada);
    }

    public Entrada actualizar(String id, Entrada datos) {
        Entrada actual = obtener(id);

        validarReferencias(datos);

        actual.reservaId = datos.reservaId;
        actual.asientoId = datos.asientoId;
        actual.precio = datos.precio;
        actual.estado = datos.estado;
        actual.utilizada = datos.utilizada;

        return repository.save(actual);
    }

    public void eliminar(String id) {
        Entrada entrada = obtener(id);
        repository.delete(entrada);
    }

    
private void validarReferencias(Entrada entrada) {

    Reserva reserva = reservaRepository
            .findById(entrada.reservaId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La reserva indicada no existe"));

    Funcion funcion = funcionRepository
            .findById(reserva.funcionId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La función indicada no existe"));

    Asiento asiento = asientoRepository
            .findById(entrada.asientoId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El asiento indicado no existe"));

    if (!funcion.activa) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La función no está activa");
    }

    if (!asiento.activo ||
            !asiento.salaId.equals(funcion.salaId)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El asiento no está disponible en esta sala");
    }

    for (Entrada existente :
            repository.buscarPorFuncion(funcion.id)) {

        if (existente.asientoId.equals(entrada.asientoId)
                && !existente.id.equals(entrada.id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este asiento ya está reservado");
        }
    }
}

}
