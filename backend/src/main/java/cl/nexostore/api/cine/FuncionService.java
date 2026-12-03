
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FuncionService {

    private final FuncionRepository repository;
    private final PeliculaRepository peliculaRepository;
    private final SalaRepository salaRepository;

    public FuncionService(
            FuncionRepository repository,
            PeliculaRepository peliculaRepository,
            SalaRepository salaRepository) {
        this.repository = repository;
        this.peliculaRepository = peliculaRepository;
        this.salaRepository = salaRepository;
    }

    public List<Funcion> listar() {
        return repository.findAll();
    }

    public Funcion obtener(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Funcion no encontrada"));
    }

    public Funcion crear(Funcion funcion) {
        if (repository.existsById(funcion.id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La funcion ya existe");
        }

        validarReferencias(funcion);
        return repository.save(funcion);
    }

    public Funcion actualizar(String id, Funcion datos) {
        Funcion actual = obtener(id);

        validarReferencias(datos);

        actual.peliculaId = datos.peliculaId;
        actual.salaId = datos.salaId;
        actual.fecha = datos.fecha;
        actual.hora = datos.hora;
        actual.precio = datos.precio;
        actual.activa = datos.activa;

        return repository.save(actual);
    }

    public void eliminar(String id) {
        Funcion funcion = obtener(id);
        repository.delete(funcion);
    }

    private void validarReferencias(Funcion funcion) {
        if (funcion.peliculaId == null ||
                !peliculaRepository.existsById(funcion.peliculaId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La pelicula no existe");
        }

        if (funcion.salaId == null ||
                !salaRepository.existsById(funcion.salaId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La sala no existe");
        }
    }
}
