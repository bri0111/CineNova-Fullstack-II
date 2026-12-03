package cl.nexostore.api.cine;

import cl.nexostore.api.data.CategoryRecordRepository;
import cl.nexostore.api.data.ProductRecord;
import cl.nexostore.api.data.ProductRecordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PeliculaService {
    private final PeliculaRepository peliculas;
    private final ProductRecordRepository productos;
    private final CategoryRecordRepository categorias;
    private final ObjectMapper mapper;

    public PeliculaService(PeliculaRepository peliculas, ProductRecordRepository productos,
                           CategoryRecordRepository categorias, ObjectMapper mapper) {
        this.peliculas = peliculas;
        this.productos = productos;
        this.categorias = categorias;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<Pelicula> listar() {
        return peliculas.findAll().stream()
                .sorted(Comparator.comparing(p -> p.titulo.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Transactional(readOnly = true)
    public Pelicula buscar(String id) {
        return peliculas.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Pelicula no encontrada"));
    }

    @Transactional
    public Pelicula crear(Pelicula nueva) {
        validarGenero(nueva.genero);
        nueva.id = "CIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        Pelicula creada = peliculas.save(nueva);
        sincronizarCartelera(creada);
        return creada;
    }

    @Transactional
    public Pelicula actualizar(String id, Pelicula cambios) {
        Pelicula actual = buscar(id);
        validarGenero(cambios.genero);
        actual.titulo = cambios.titulo;
        actual.genero = cambios.genero;
        actual.duracionMinutos = cambios.duracionMinutos;
        actual.sinopsis = cambios.sinopsis == null ? "" : cambios.sinopsis;
        actual.precioEntrada = cambios.precioEntrada;
        actual.afiche = cambios.afiche == null ? "" : cambios.afiche;
        actual.disponible = cambios.disponible;
        Pelicula guardada = peliculas.save(actual);
        sincronizarCartelera(guardada);
        return guardada;
    }

    @Transactional
    public void eliminar(String id) {
        if (!peliculas.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pelicula no encontrada");
        }
        // Retirar tambien de la cartelera React antigua mientras migramos la interfaz.
        productos.deleteById(id);
        peliculas.deleteById(id);
    }

    private void validarGenero(String genero) {
        if (genero == null || !categorias.existsById(genero)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El genero debe ser una categoria existente: accion, ciencia-ficcion, suspenso, aventura o animacion");
        }
    }

    private void sincronizarCartelera(Pelicula pelicula) {
        ProductRecord producto = productos.findById(pelicula.id).orElseGet(ProductRecord::new);
        boolean esNuevo = producto.id == null;
        producto.id = pelicula.id;
        producto.name = pelicula.titulo;
        producto.categoryId = pelicula.genero;
        producto.price = pelicula.precioEntrada;
        if (esNuevo) {
            producto.oldPrice = BigDecimal.ZERO;
            producto.stock = 50;
        }
        producto.stock = pelicula.disponible ? Math.max(producto.stock, 1) : 0;
        producto.description = pelicula.sinopsis == null ? "" : pelicula.sinopsis;
        producto.art = pelicula.afiche == null ? "" : pelicula.afiche;
        producto.badge = esNuevo ? "CARTELERA" : (producto.badge == null ? "" : producto.badge);
        producto.color = producto.color == null ? "#b88b51" : producto.color;

        ObjectNode json;
        try {
            json = (ObjectNode) mapper.readTree(producto.payload == null ? "{}" : producto.payload);
        } catch (Exception ignored) {
            json = mapper.createObjectNode();
        }
        json.put("id", producto.id);
        json.put("name", producto.name);
        json.put("categoryId", producto.categoryId);
        json.put("price", producto.price);
        json.put("oldPrice", producto.oldPrice == null ? BigDecimal.ZERO : producto.oldPrice);
        json.put("stock", producto.stock);
        json.put("description", producto.description);
        json.put("art", producto.art);
        json.put("badge", producto.badge);
        json.put("color", producto.color);
        producto.payload = json.toString();
        productos.save(producto);
    }
}
