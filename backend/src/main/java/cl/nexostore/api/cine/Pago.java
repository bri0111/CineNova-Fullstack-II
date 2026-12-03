
package cl.nexostore.api.cine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entidad 7/8: pagos asociados a reservas de CineNova. */
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @NotBlank(message = "El ID es obligatorio")
    @Column(length = 50)
    public String id;

    @NotBlank(message = "El ID de la reserva es obligatorio")
    @Column(nullable = false, length = 50)
    public String reservaId;

    @NotNull(message = "El monto es obligatorio")
    @Min(value = 0, message = "El monto no puede ser negativo")
    @Column(nullable = false)
    public Integer monto;

    @NotBlank(message = "El metodo de pago es obligatorio")
    @Column(nullable = false, length = 40)
    public String metodoPago;

    @NotBlank(message = "El estado es obligatorio")
    @Column(nullable = false, length = 30)
    public String estado;

    @Column(length = 100)
    public String referencia;

    public Pago() { }
}
