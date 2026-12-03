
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
@RequestMapping("/api/entradas")
public class EntradaController {

    private final EntradaService service;

    public EntradaController(EntradaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Entrada> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Entrada obtener(@PathVariable String id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Entrada> crear(
            @Valid @RequestBody Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(entrada));
    }

    @PutMapping("/{id}")
    public Entrada actualizar(
            @PathVariable String id,
            @Valid @RequestBody Entrada entrada) {
        return service.actualizar(id, entrada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable String id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
