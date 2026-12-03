
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AsientoRepository
        extends JpaRepository<Asiento, String> {

    // Evitar asientos duplicados
    boolean existsBySalaIdAndFilaAndNumero(
            String salaId,
            String fila,
            Integer numero
    );

    boolean existsBySalaIdAndFilaAndNumeroAndIdNot(
            String salaId,
            String fila,
            Integer numero,
            String id
    );

    // Obtener los asientos activos de una sala
    // ordenados por fila y número
    List<Asiento> findBySalaIdAndActivoTrueOrderByFilaAscNumeroAsc(
            String salaId
    );
}
