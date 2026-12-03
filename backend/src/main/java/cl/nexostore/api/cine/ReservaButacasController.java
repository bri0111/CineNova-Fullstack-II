
package cl.nexostore.api.cine;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservas-butacas")
public class ReservaButacasController {

    private final ReservaButacasService service;

    public ReservaButacasController(
            ReservaButacasService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Reserva> reservar(
            @Valid @RequestBody SolicitudReserva solicitud,
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Reserva reserva = service.reservar(
                solicitud,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reserva);
    }
}
