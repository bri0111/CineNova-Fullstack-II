
package cl.nexostore.api.cine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entidad 2/8: salas donde se programaran las funciones de CineNova. */
@Entity
@Table(name = "salas")
public class Sala {
    @Id
    @Column(length = 50)
    public String id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 100)
    public String nombre;

    @NotNull(message = "La capacidad es obligatoria")
    @Min(value = 1, message = "La capacidad debe ser al menos 1")
    @Max(value = 500, message = "La capacidad maxima es 500")
    @Column(nullable = false)
    public Integer capacidad;

    @NotBlank(message = "El tipo es obligatorio (2D, 3D, VIP, etc.)")
    @Column(nullable = false, length = 40)
    public String tipo;

    @Column(nullable = false)
    public boolean activa = true;

    public Sala() { }
}
