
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
@RequestMapping("/api/funciones")
public class FuncionController {

    private final FuncionService service;

    public FuncionController(FuncionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Funcion> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Funcion obtener(@PathVariable String id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Funcion> crear(
            @Valid @RequestBody Funcion funcion) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(funcion));
    }

    @PutMapping("/{id}")
    public Funcion actualizar(
            @PathVariable String id,
            @Valid @RequestBody Funcion funcion) {
        return service.actualizar(id, funcion);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable String id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
