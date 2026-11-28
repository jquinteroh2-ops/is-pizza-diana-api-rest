package co.pizzadiana.api.service;

import co.pizzadiana.api.domain.model.Insumo;
import co.pizzadiana.api.domain.model.Enums.TipoMovimiento;
import co.pizzadiana.api.dto.InsumoDtos.AjusteInventarioRequest;
import co.pizzadiana.api.dto.InsumoDtos.EntradaInventarioRequest;
import co.pizzadiana.api.dto.InsumoDtos.InsumoResponse;
import co.pizzadiana.api.dto.InsumoDtos.MovimientoResponse;
import java.math.BigDecimal;
import java.util.List;

/** Todo lo que cambia el stock pasa por aquí y deja un movimiento en el kardex (RN-07). */
public interface InventarioService {

    InsumoResponse registrarEntrada(Long insumoId, EntradaInventarioRequest request);

    InsumoResponse ajustarPorConteo(Long insumoId, AjusteInventarioRequest request);

    List<MovimientoResponse> kardex(Long insumoId);

    List<InsumoResponse> alertasStockBajo();

    /** Usado por las ventas: cambia el stock de un insumo ya bloqueado y registra el movimiento. */
    void aplicarMovimiento(Insumo insumo, TipoMovimiento tipo, BigDecimal cantidad, String motivo, Long ventaId);
}
