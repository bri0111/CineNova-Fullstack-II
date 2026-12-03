
package cl.nexostore.api.cine;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EntradaRepository
        extends JpaRepository<Entrada, String> {

    @Query("""
        SELECT e
        FROM Entrada e, Reserva r
        WHERE e.reservaId = r.id
        AND r.funcionId = :funcionId
        """)
    List<Entrada> buscarPorFuncion(
            @Param("funcionId") String funcionId
    );
}
