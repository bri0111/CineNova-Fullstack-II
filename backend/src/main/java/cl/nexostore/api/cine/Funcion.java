
package cl.nexostore.api.cine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entidad 3/8: funciones programadas en CineNova. */
@Entity
@Table(name = "funciones")
public class Funcion {

    @Id
    @NotBlank(message = "El ID es obligatorio")
    @Column(length = 50)
    public String id;

    @NotBlank(message = "El ID de la pelicula es obligatorio")
    @Column(nullable = false, length = 50)
    public String peliculaId;

    @NotBlank(message = "El ID de la sala es obligatorio")
    @Column(nullable = false, length = 50)
    public String salaId;

    @NotBlank(message = "La fecha es obligatoria")
    @Column(nullable = false, length = 10)
    public String fecha;

    @NotBlank(message = "La hora es obligatoria")
    @Column(nullable = false, length = 5)
    public String hora;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Column(nullable = false)
    public Integer precio;

    @Column(nullable = false)
    public boolean activa = true;

    public Funcion() { }
}
