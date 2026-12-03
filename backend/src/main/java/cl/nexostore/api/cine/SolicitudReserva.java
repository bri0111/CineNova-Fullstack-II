
package cl.nexostore.api.cine;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record SolicitudReserva(

        @NotBlank(message = "Debes seleccionar una función")
        String funcionId,

        @NotEmpty(message = "Debes seleccionar al menos un asiento")
        List<@NotBlank String> asientosIds

) {
}
