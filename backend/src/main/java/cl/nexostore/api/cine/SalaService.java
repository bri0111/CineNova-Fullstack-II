package cl.nexostore.api.cine;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class SalaService {
    private final SalaRepository salas;

    public SalaService(SalaRepository salas) {
        this.salas = salas;
    }

    @Transactional(readOnly = true)
    public List<Sala> listar() {
        return salas.findAll().stream()
                .sorted(Comparator.comparing(s -> s.nombre.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Transactional(readOnly = true)
    public Sala buscar(String id) {
        return salas.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Sala no encontrada"));
    }

    @Transactional
    public Sala crear(Sala nueva) {
        nueva.id = "SAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return salas.save(nueva);
    }

    @Transactional
    public Sala actualizar(String id, Sala cambios) {
        Sala existente = buscar(id);
        existente.nombre = cambios.nombre;
        existente.capacidad = cambios.capacidad;
        existente.tipo = cambios.tipo;
        existente.activa = cambios.activa;
        return salas.save(existente);
    }

    @Transactional
    public void eliminar(String id) {
        if (!salas.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sala no encontrada");
        }
        salas.deleteById(id);
    }
}
