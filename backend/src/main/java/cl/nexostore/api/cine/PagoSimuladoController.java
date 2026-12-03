
package cl.nexostore.api.cine;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/pago-simulado")
public class PagoSimuladoController {

    private final PagoSimuladoService service;

    public PagoSimuladoController(PagoSimuladoService service) {
        this.service = service;
    }

    public record SolicitudPago(
            @NotBlank String reservaId,
            @NotBlank String metodoPago,
            boolean simularRechazo
    ) {}

    @PostMapping
    public ResponseEntity<Pago> pagar(
            @Valid @RequestBody SolicitudPago solicitud,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Pago pago = service.procesar(
                solicitud.reservaId(),
                authentication.getName(),
                solicitud.metodoPago(),
                solicitud.simularRechazo()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pago);
    }
}
