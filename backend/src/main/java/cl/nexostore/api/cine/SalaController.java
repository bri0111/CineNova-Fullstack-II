package cl.nexostore.api.cine;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salas")
@Tag(name = "02 - Salas", description = "CRUD de salas de CineNova (H2)")
public class SalaController {
    private final SalaService service;

    public SalaController(SalaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todas las salas")
    public List<Sala> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar sala por ID")
    public Sala buscar(@PathVariable("id") String id) {
        return service.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Crear sala (ADMIN)")
    public ResponseEntity<Sala> crear(@Valid @RequestBody Sala sala) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(sala));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar sala (ADMIN)")
    public Sala editar(@PathVariable("id") String id, @Valid @RequestBody Sala sala) {
        return service.actualizar(id, sala);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar sala (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable("id") String id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
