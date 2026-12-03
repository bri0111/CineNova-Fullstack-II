
package cl.nexostore.api.cine;

import java.io.InputStream;
import java.math.BigDecimal;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import cl.nexostore.api.data.ProductRecord;
import cl.nexostore.api.data.ProductRecordRepository;

@Component
public class CarteleraMigracion {

    private final ProductRecordRepository productos;
    private final PeliculaRepository peliculas;
    private final ObjectMapper mapper;

    public CarteleraMigracion(
            ProductRecordRepository productos,
            PeliculaRepository peliculas,
            ObjectMapper mapper) {

        this.productos = productos;
        this.peliculas = peliculas;
        this.mapper = mapper;
    }

    @Transactional
    @EventListener(ApplicationReadyEvent.class)
    public void actualizarCartelera() throws Exception {

        // La migracion se ejecuta solo si sigue
        // presente el catalogo antiguo.
        ProductRecord primera = productos.findById("CIN001")
                .orElse(null);

        if (primera == null ||
                !"Órbita de Cristal".equals(primera.name)) {
            return;
        }

        try (InputStream in = new ClassPathResource(
                "store-seed.json").getInputStream()) {

            JsonNode datos = mapper.readTree(in);

            for (JsonNode item : datos.path("products")) {

                String id = item.path("id").asText();

                ProductRecord producto = productos.findById(id)
                        .orElse(null);

                if (producto == null) {
                    continue;
                }

                // Actualizar catalogo publico
                producto.name = item.path("name").asText();
                producto.categoryId =
                        item.path("categoryId").asText();
                producto.price = new BigDecimal(
                        item.path("price").asText("0"));
                producto.oldPrice = new BigDecimal(
                        item.path("oldPrice").asText("0"));
                producto.stock = item.path("stock").asInt();
                producto.badge = item.path("badge").asText("");
                producto.art = item.path("art").asText("");
                producto.color = item.path("color").asText("");
                producto.description =
                        item.path("description").asText("");
                producto.payload = item.toString();

                productos.save(producto);

                // Actualizar entidad Pelicula
                Pelicula pelicula = peliculas.findById(id)
                        .orElseGet(Pelicula::new);

                pelicula.id = id;
                pelicula.titulo = producto.name;
                pelicula.genero = producto.categoryId;
                pelicula.precioEntrada = producto.price;
                pelicula.sinopsis = producto.description;
                pelicula.afiche = producto.art;
                pelicula.disponible = producto.stock > 0;

                if (pelicula.duracionMinutos == null) {
                    pelicula.duracionMinutos = 100;
                }

                peliculas.save(pelicula);
            }
        }

        System.out.println(
                "CineNova: cartelera actualizada correctamente");
    }
}
