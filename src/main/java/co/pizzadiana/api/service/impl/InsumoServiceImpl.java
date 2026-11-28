package co.pizzadiana.api.service.impl;

import co.pizzadiana.api.domain.exception.Excepciones.RecursoDuplicadoException;
import co.pizzadiana.api.domain.exception.Excepciones.RecursoNoEncontradoException;
import co.pizzadiana.api.domain.model.Enums.TipoMovimiento;
import co.pizzadiana.api.domain.model.Insumo;
import co.pizzadiana.api.domain.model.MovimientoInventario;
import co.pizzadiana.api.dto.InsumoDtos.ActualizarInsumoRequest;
import co.pizzadiana.api.dto.InsumoDtos.CrearInsumoRequest;
import co.pizzadiana.api.dto.InsumoDtos.InsumoResponse;
import co.pizzadiana.api.mapper.DtoMapper;
import co.pizzadiana.api.repository.InsumoRepository;
import co.pizzadiana.api.repository.MovimientoInventarioRepository;
import co.pizzadiana.api.service.InsumoService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InsumoServiceImpl implements InsumoService {

    private final InsumoRepository insumos;
    private final MovimientoInventarioRepository movimientos;
    private final DtoMapper mapper;

    public InsumoServiceImpl(InsumoRepository insumos, MovimientoInventarioRepository movimientos, DtoMapper mapper) {
        this.insumos = insumos;
        this.movimientos = movimientos;
        this.mapper = mapper;
    }

    @Override
    public InsumoResponse crear(CrearInsumoRequest request) {
        if (insumos.existsByNombreIgnoreCase(request.nombre().trim())) {      // RN-06
            throw new RecursoDuplicadoException("Ya existe un insumo llamado " + request.nombre().trim() + ".");
        }
        Insumo insumo = new Insumo(request.nombre(), request.categoria(), request.unidad(), request.stockMinimo());
        insumos.save(insumo);
        if (request.cantidadInicial().signum() > 0) {
            insumo.ingresar(request.cantidadInicial());
            movimientos.save(new MovimientoInventario(insumo, TipoMovimiento.INICIAL, request.cantidadInicial(),
                    "Inventario inicial", null));
        }
        return mapper.toResponse(insumo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InsumoResponse> listar() {
        return insumos.findByActivoTrueOrderByNombre().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InsumoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Override
    public InsumoResponse actualizar(Long id, ActualizarInsumoRequest request) {
        Insumo insumo = buscar(id);
        if (insumos.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw new RecursoDuplicadoException("Ya existe otro insumo llamado " + request.nombre().trim() + ".");
        }
        insumo.actualizarDatos(request.nombre(), request.categoria(), request.stockMinimo());
        return mapper.toResponse(insumo);
    }

    /** Borrado lógico: el insumo tiene historial (kardex y ventas) que no se debe perder. */
    @Override
    public void desactivar(Long id) {
        buscar(id).desactivar();
    }

    private Insumo buscar(Long id) {
        return insumos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Insumo", id));
    }
}
