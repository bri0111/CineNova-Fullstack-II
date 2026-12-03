
package cl.nexostore.api.cine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entidad 5/8: reservas de funciones en CineNova. */
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @NotBlank(message = "El ID es obligatorio")
    @Column(length = 50)
    public String id;

    @NotBlank(message = "El ID de la funcion es obligatorio")
    @Column(nullable = false, length = 50)
    public String funcionId;

    @NotBlank(message = "El ID del usuario es obligatorio")
    @Column(nullable = false, length = 50)
    public String usuarioId;

    @NotNull(message = "La cantidad de entradas es obligatoria")
    @Min(value = 1, message = "Debe reservar al menos una entrada")
    @Column(nullable = false)
    public Integer cantidadEntradas;

    @NotNull(message = "El total es obligatorio")
    @Min(value = 0, message = "El total no puede ser negativo")
    @Column(nullable = false)
    public Integer total;

    @NotBlank(message = "El estado es obligatorio")
    @Column(nullable = false, length = 30)
    public String estado;

    public Reserva() { }
}
