package co.pizzadiana.api.service.impl;

import co.pizzadiana.api.domain.exception.Excepciones.RecursoNoEncontradoException;
import co.pizzadiana.api.domain.model.Enums.TipoMovimiento;
import co.pizzadiana.api.domain.model.Insumo;
import co.pizzadiana.api.domain.model.MovimientoInventario;
import co.pizzadiana.api.dto.InsumoDtos.AjusteInventarioRequest;
import co.pizzadiana.api.dto.InsumoDtos.EntradaInventarioRequest;
import co.pizzadiana.api.dto.InsumoDtos.InsumoResponse;
import co.pizzadiana.api.dto.InsumoDtos.MovimientoResponse;
import co.pizzadiana.api.mapper.DtoMapper;
import co.pizzadiana.api.repository.InsumoRepository;
import co.pizzadiana.api.repository.MovimientoInventarioRepository;
import co.pizzadiana.api.service.InventarioService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventarioServiceImpl implements InventarioService {

    private final InsumoRepository insumos;
    private final MovimientoInventarioRepository movimientos;
    private final DtoMapper mapper;

    public InventarioServiceImpl(InsumoRepository insumos, MovimientoInventarioRepository movimientos, DtoMapper mapper) {
        this.insumos = insumos;
        this.movimientos = movimientos;
        this.mapper = mapper;
    }

    @Override
    public InsumoResponse registrarEntrada(Long insumoId, EntradaInventarioRequest request) {
        Insumo insumo = bloquear(insumoId);
        aplicarMovimiento(insumo, TipoMovimiento.ENTRADA, request.cantidad(), request.motivo(), null);
        return mapper.toResponse(insumo);
    }

    @Override
    public InsumoResponse ajustarPorConteo(Long insumoId, AjusteInventarioRequest request) {
        Insumo insumo = bloquear(insumoId);
        BigDecimal diferencia = request.cantidadContada().subtract(insumo.getCantidadActual());
        insumo.ajustarA(request.cantidadContada());
        movimientos.save(new MovimientoInventario(insumo, TipoMovimiento.AJUSTE, diferencia, request.motivo(), null));
        return mapper.toResponse(insumo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> kardex(Long insumoId) {
        if (!insumos.existsById(insumoId)) {
            throw new RecursoNoEncontradoException("Insumo", insumoId);
        }
        return movimientos.findByInsumoIdOrderByFechaDescIdDesc(insumoId).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InsumoResponse> alertasStockBajo() {
        return insumos.findEnAlerta().stream().map(mapper::toResponse).toList();
    }

    @Override
    public void aplicarMovimiento(Insumo insumo, TipoMovimiento tipo, BigDecimal cantidad, String motivo, Long ventaId) {
        BigDecimal delta;
        if (tipo == TipoMovimiento.VENTA) {
            insumo.descontar(cantidad);          // RN-01: lanza StockInsuficienteException si no alcanza
            delta = cantidad.negate();
        } else {
            insumo.ingresar(cantidad);           // ENTRADA o ANULACION
            delta = cantidad;
        }
        movimientos.save(new MovimientoInventario(insumo, tipo, delta, motivo, ventaId));
    }

    private Insumo bloquear(Long id) {
        return insumos.findByIdParaActualizar(id).orElseThrow(() -> new RecursoNoEncontradoException("Insumo", id));
    }
}
