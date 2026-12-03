package cl.nexostore.api.cine;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cl.nexostore.api.data.ProductRecord;
import cl.nexostore.api.data.ProductRecordRepository;

/** Copia una sola vez las peliculas existentes del catalogo a la tabla peliculas. */
@Component
public class PeliculaInicializador {
    private final PeliculaRepository peliculas;
    private final ProductRecordRepository productos;

    public PeliculaInicializador(PeliculaRepository peliculas, ProductRecordRepository productos) {
        this.peliculas = peliculas;
        this.productos = productos;
    }

    @Transactional
    @Order(0)
    @EventListener(ApplicationReadyEvent.class)
    public void inicializar() {
        for (ProductRecord producto : productos.findAll()) {
            if (peliculas.existsById(producto.id)) continue;
            Pelicula pelicula = new Pelicula();
            pelicula.id = producto.id;
            pelicula.titulo = producto.name;
            pelicula.genero = producto.categoryId;
            pelicula.duracionMinutos = 100; // Dato inicial editable en el CRUD.
            pelicula.sinopsis = producto.description;
            pelicula.precioEntrada = producto.price;
            pelicula.afiche = producto.art;
            pelicula.disponible = producto.stock > 0;
            peliculas.save(pelicula);
        }
    }
}
