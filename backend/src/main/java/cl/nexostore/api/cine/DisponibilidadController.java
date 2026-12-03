
package cl.nexostore.api.cine;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/disponibilidad")
public class DisponibilidadController {

    private final FuncionRepository funciones;
    private final AsientoRepository asientos;
    private final EntradaRepository entradas;
    private final ReservaRepository reservas;

    public DisponibilidadController(
            FuncionRepository funciones,
            AsientoRepository asientos,
            EntradaRepository entradas,
            ReservaRepository reservas) {

        this.funciones = funciones;
        this.asientos = asientos;
        this.entradas = entradas;
        this.reservas = reservas;
    }

    public record ButacaDisponible(
            String id,
            String fila,
            Integer numero,
            String tipo,
            boolean ocupada
    ) {}

    @GetMapping("/{funcionId}")
    public List<ButacaDisponible> consultar(
            @PathVariable String funcionId) {

        Funcion funcion = funciones.findById(funcionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Función no encontrada"));

        Set<String> ocupados = entradas
                .buscarPorFuncion(funcionId)
                .stream()
                .filter(e -> {
                    Reserva reserva = reservas
                            .findById(e.reservaId)
                            .orElse(null);

                    return reserva != null
                            && !"cancelada".equalsIgnoreCase(
                                    reserva.estado)
                            && !"cancelado".equalsIgnoreCase(
                                    e.estado);
                })
                .map(e -> e.asientoId)
                .collect(Collectors.toSet());

        return asientos
                .findBySalaIdAndActivoTrueOrderByFilaAscNumeroAsc(
                        funcion.salaId)
                .stream()
                .map(a -> new ButacaDisponible(
                        a.id,
                        a.fila,
                        a.numero,
                        a.tipo,
                        ocupados.contains(a.id)
                ))
                .toList();
    }
}
