package cl.nexostore.api.cine;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/peliculas")
@Tag(name = "01 - Peliculas", description = "CRUD de peliculas de CineNova (H2)")
public class PeliculaController {
    private final PeliculaService service;

    public PeliculaController(PeliculaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todas las peliculas")
    public List<Pelicula> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar pelicula por ID")
    public Pelicula buscar(@PathVariable("id") String id) {
        return service.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Crear pelicula (ADMIN)")
    public ResponseEntity<Pelicula> crear(@Valid @RequestBody Pelicula pelicula) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(pelicula));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar pelicula (ADMIN)")
    public Pelicula editar(@PathVariable("id") String id, @Valid @RequestBody Pelicula pelicula) {
        return service.actualizar(id, pelicula);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar pelicula (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable("id") String id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
