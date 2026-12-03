
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AsientoService {

    private final AsientoRepository repository;
    private final SalaRepository salaRepository;

    public AsientoService(
            AsientoRepository repository,
            SalaRepository salaRepository) {
        this.repository = repository;
        this.salaRepository = salaRepository;
    }

    public List<Asiento> listar() {
        return repository.findAll();
    }

    public Asiento obtener(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Asiento no encontrado"));
    }

    public Asiento crear(Asiento asiento) {
        if (repository.existsById(asiento.id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El asiento ya existe");
        }

        validarSala(asiento.salaId);

        if (repository.existsBySalaIdAndFilaAndNumero(
                asiento.salaId, asiento.fila, asiento.numero)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un asiento con esa fila y numero en la sala");
        }

        return repository.save(asiento);
    }

    public Asiento actualizar(String id, Asiento datos) {
        Asiento actual = obtener(id);

        validarSala(datos.salaId);

        if (repository.existsBySalaIdAndFilaAndNumeroAndIdNot(
                datos.salaId, datos.fila, datos.numero, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro asiento con esa fila y numero en la sala");
        }

        actual.salaId = datos.salaId;
        actual.fila = datos.fila;
        actual.numero = datos.numero;
        actual.tipo = datos.tipo;
        actual.activo = datos.activo;

        return repository.save(actual);
    }

    public void eliminar(String id) {
        Asiento asiento = obtener(id);
        repository.delete(asiento);
    }

    private void validarSala(String salaId) {
        if (salaId == null || !salaRepository.existsById(salaId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La sala indicada no existe");
        }
    }
}
