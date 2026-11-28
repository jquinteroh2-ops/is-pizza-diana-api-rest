package co.pizzadiana.api.repository;

import co.pizzadiana.api.domain.model.Enums.EstadoVenta;
import co.pizzadiana.api.domain.model.Venta;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findByFechaBetweenOrderByFechaDesc(OffsetDateTime desde, OffsetDateTime hasta);

    List<Venta> findByFechaBetweenAndEstado(OffsetDateTime desde, OffsetDateTime hasta, EstadoVenta estado);
}
