
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/asientos")
public class AsientoController {

    private final AsientoService service;

    public AsientoController(AsientoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Asiento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Asiento obtener(@PathVariable String id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Asiento> crear(
            @Valid @RequestBody Asiento asiento) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(asiento));
    }

    @PutMapping("/{id}")
    public Asiento actualizar(
            @PathVariable String id,
            @Valid @RequestBody Asiento asiento) {
        return service.actualizar(id, asiento);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable String id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
