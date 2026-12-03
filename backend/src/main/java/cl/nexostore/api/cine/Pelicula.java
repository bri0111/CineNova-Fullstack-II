package cl.nexostore.api.cine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Entidad 1/8: peliculas del cine, persistida en H2. */
@Entity
@Table(name = "peliculas")
public class Pelicula {

    @Id
    @Column(length = 80)
    public String id;

    @NotBlank
    @Column(nullable = false, length = 200)
    public String titulo;

    // Debe ser el ID de una de las categorias del catalogo (accion, aventura, etc.).
    @NotBlank
    @Column(nullable = false, length = 80)
    public String genero;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    public Integer duracionMinutos = 100;

    @Column(length = 3000)
    public String sinopsis = "";

    @NotNull
    @PositiveOrZero
    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal precioEntrada = BigDecimal.ZERO;

    // Nombre del afiche que utiliza el frontend, por ejemplo cine-cin001.
    @Column(length = 100)
    public String afiche = "";

    @Column(nullable = false)
    public boolean disponible = true;

    public Pelicula() { }
}
