package co.pizzadiana.api.mapper;

import co.pizzadiana.api.domain.model.Insumo;
import co.pizzadiana.api.domain.model.MovimientoInventario;
import co.pizzadiana.api.domain.model.Producto;
import co.pizzadiana.api.domain.model.Venta;
import co.pizzadiana.api.dto.InsumoDtos.InsumoResponse;
import co.pizzadiana.api.dto.InsumoDtos.MovimientoResponse;
import co.pizzadiana.api.dto.ProductoDtos.LineaRecetaResponse;
import co.pizzadiana.api.dto.ProductoDtos.ProductoResponse;
import co.pizzadiana.api.dto.VentaDtos.DetalleVentaResponse;
import co.pizzadiana.api.dto.VentaDtos.VentaResponse;
import org.springframework.stereotype.Component;

/** Convierte entidades en DTO de respuesta. Las entidades nunca salen directamente por la API. */
@Component
public class DtoMapper {

    public InsumoResponse toResponse(Insumo i) {
        return new InsumoResponse(i.getId(), i.getNombre(), i.getCategoria(), i.getUnidad(),
                i.getCantidadActual().stripTrailingZeros(), i.getStockMinimo().stripTrailingZeros(), i.enAlerta(),
                i.isActivo(), i.getActualizadoEn());
    }

    public MovimientoResponse toResponse(MovimientoInventario m) {
        return new MovimientoResponse(m.getId(), m.getTipo().name(), m.getCantidad().stripTrailingZeros(),
                m.getSaldo().stripTrailingZeros(), m.getMotivo(), m.getVentaId(), m.getFecha());
    }

    public ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getCategoria(), p.getPrecio(), p.isActivo(),
                p.getReceta().stream().map(l -> new LineaRecetaResponse(l.getInsumo().getId(), l.getInsumo().getNombre(),
                        l.getInsumo().getUnidad().name(), l.getCantidadPorUnidad().stripTrailingZeros())).toList());
    }

    public VentaResponse toResponse(Venta v) {
        return new VentaResponse(v.getId(), v.getFecha(), v.getCajero(), v.getEstado().name(), v.getTotal(),
                v.getMotivoAnulacion(),
                v.getDetalles().stream().map(d -> new DetalleVentaResponse(d.getProducto().getId(), d.getNombreProducto(),
                        d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal())).toList());
    }
}
