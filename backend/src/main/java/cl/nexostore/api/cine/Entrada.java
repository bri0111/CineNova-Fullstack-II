
package cl.nexostore.api.cine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entidad 6/8: entradas asociadas a reservas de CineNova. */
@Entity
@Table(name = "entradas")
public class Entrada {

    @Id
    @NotBlank(message = "El ID es obligatorio")
    @Column(length = 50)
    public String id;

    @NotBlank(message = "El ID de la reserva es obligatorio")
    @Column(nullable = false, length = 50)
    public String reservaId;

    @NotBlank(message = "El ID del asiento es obligatorio")
    @Column(nullable = false, length = 50)
    public String asientoId;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Column(nullable = false)
    public Integer precio;

    @NotBlank(message = "El estado es obligatorio")
    @Column(nullable = false, length = 30)
    public String estado;

    @Column(nullable = false)
    public boolean utilizada = false;

    public Entrada() { }
}
