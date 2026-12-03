
package cl.nexostore.api.cine;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CineNovaDatosIniciales {

    private final PeliculaRepository peliculas;
    private final SalaRepository salas;
    private final FuncionRepository funciones;
    private final AsientoRepository asientos;

    public CineNovaDatosIniciales(
            PeliculaRepository peliculas,
            SalaRepository salas,
            FuncionRepository funciones,
            AsientoRepository asientos) {

        this.peliculas = peliculas;
        this.salas = salas;
        this.funciones = funciones;
        this.asientos = asientos;
    }

    @Transactional
    @Order(1)
    @EventListener(ApplicationReadyEvent.class)
    public void inicializar() {

        crearSala("DEMO-SALA-01", "Sala 1", 20, "2D");
        crearSala("DEMO-SALA-02", "Sala 2", 20, "VIP");

        crearAsientos("DEMO-SALA-01");
        crearAsientos("DEMO-SALA-02");

        List<Pelicula> disponibles = peliculas.findAll()
                .stream()
                .filter(p -> p.disponible)
                .sorted(Comparator.comparing(p -> p.id))
                .toList();

        if (disponibles.isEmpty()) {
            return;
        }

        String fecha = LocalDate.now().plusDays(7).toString();

        crearFuncion(
                "DEMO-FUNC-01",
                disponibles.get(0).id,
                "DEMO-SALA-01",
                fecha,
                "18:00",
                6000
        );

        if (disponibles.size() > 1) {
            crearFuncion(
                    "DEMO-FUNC-02",
                    disponibles.get(1).id,
                    "DEMO-SALA-02",
                    fecha,
                    "20:00",
                    8000
            );
        }
    }

    private void crearSala(
            String id,
            String nombre,
            int capacidad,
            String tipo) {

        if (salas.existsById(id)) return;

        Sala sala = new Sala();
        sala.id = id;
        sala.nombre = nombre;
        sala.capacidad = capacidad;
        sala.tipo = tipo;
        sala.activa = true;

        salas.save(sala);
    }

    private void crearAsientos(String salaId) {

        for (char fila = 'A'; fila <= 'D'; fila++) {
            for (int numero = 1; numero <= 5; numero++) {

                String id = salaId + "-" + fila + numero;

                if (asientos.existsById(id)) continue;

                Asiento asiento = new Asiento();
                asiento.id = id;
                asiento.salaId = salaId;
                asiento.fila = String.valueOf(fila);
                asiento.numero = numero;
                asiento.tipo = "ESTANDAR";
                asiento.activo = true;

                asientos.save(asiento);
            }
        }
    }

    private void crearFuncion(
            String id,
            String peliculaId,
            String salaId,
            String fecha,
            String hora,
            int precio) {

        if (funciones.existsById(id)) return;

        Funcion funcion = new Funcion();
        funcion.id = id;
        funcion.peliculaId = peliculaId;
        funcion.salaId = salaId;
        funcion.fecha = fecha;
        funcion.hora = hora;
        funcion.precio = precio;
        funcion.activa = true;

        funciones.save(funcion);
    }
}
