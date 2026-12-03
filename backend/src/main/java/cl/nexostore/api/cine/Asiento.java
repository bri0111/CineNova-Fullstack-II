
package cl.nexostore.api.cine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entidad 4/8: asientos de las salas de CineNova. */
@Entity
@Table(name = "asientos")
public class Asiento {

    @Id
    @NotBlank(message = "El ID es obligatorio")
    @Column(length = 50)
    public String id;

    @NotBlank(message = "El ID de la sala es obligatorio")
    @Column(nullable = false, length = 50)
    public String salaId;

    @NotBlank(message = "La fila es obligatoria")
    @Column(nullable = false, length = 5)
    public String fila;

    @NotNull(message = "El numero del asiento es obligatorio")
    @Min(value = 1, message = "El numero debe ser mayor que cero")
    @Column(nullable = false)
    public Integer numero;

    @NotBlank(message = "El tipo es obligatorio")
    @Column(nullable = false, length = 30)
    public String tipo;

    @Column(nullable = false)
    public boolean activo = true;

    public Asiento() { }
}
