package co.pizzadiana.api.service.impl;

import co.pizzadiana.api.domain.exception.Excepciones.RecursoDuplicadoException;
import co.pizzadiana.api.domain.exception.Excepciones.RecursoNoEncontradoException;
import co.pizzadiana.api.domain.exception.Excepciones.ReglaNegocioException;
import co.pizzadiana.api.domain.model.Insumo;
import co.pizzadiana.api.domain.model.LineaReceta;
import co.pizzadiana.api.domain.model.Producto;
import co.pizzadiana.api.dto.ProductoDtos.ActualizarProductoRequest;
import co.pizzadiana.api.dto.ProductoDtos.CrearProductoRequest;
import co.pizzadiana.api.dto.ProductoDtos.DisponibilidadResponse;
import co.pizzadiana.api.dto.ProductoDtos.LineaRecetaRequest;
import co.pizzadiana.api.dto.ProductoDtos.ProductoResponse;
import co.pizzadiana.api.mapper.DtoMapper;
import co.pizzadiana.api.repository.InsumoRepository;
import co.pizzadiana.api.repository.ProductoRepository;
import co.pizzadiana.api.service.ProductoService;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productos;
    private final InsumoRepository insumos;
    private final DtoMapper mapper;

    public ProductoServiceImpl(ProductoRepository productos, InsumoRepository insumos, DtoMapper mapper) {
        this.productos = productos;
        this.insumos = insumos;
        this.mapper = mapper;
    }

    @Override
    public ProductoResponse crear(CrearProductoRequest request) {
        if (productos.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new RecursoDuplicadoException("Ya existe un producto llamado " + request.nombre().trim() + ".");
        }
        Producto producto = new Producto(request.nombre(), request.categoria(), request.precio());
        producto.definirReceta(construirReceta(request.receta()));
        return mapper.toResponse(productos.save(producto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productos.findByActivoTrueOrderByNombre().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Override
    public ProductoResponse actualizar(Long id, ActualizarProductoRequest request) {
        Producto producto = buscar(id);
        if (productos.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw new RecursoDuplicadoException("Ya existe otro producto llamado " + request.nombre().trim() + ".");
        }
        producto.actualizarDatos(request.nombre(), request.categoria(), request.precio());
        producto.definirReceta(construirReceta(request.receta()));
        return mapper.toResponse(producto);
    }

    /** Borrado lógico: las ventas pasadas siguen apuntando al producto. */
    @Override
    public void desactivar(Long id) {
        buscar(id).desactivar();
    }

    /** RN-09: unidades posibles = mínimo, entre los insumos de la receta, de (stock / cantidad por unidad). */
    @Override
    @Transactional(readOnly = true)
    public DisponibilidadResponse disponibilidad(Long id) {
        Producto producto = buscar(id);
        long minimo = Long.MAX_VALUE;
        String limitante = null;
        for (LineaReceta linea : producto.getReceta()) {
            long posibles = linea.getInsumo().getCantidadActual()
                    .divide(linea.getCantidadPorUnidad(), 0, RoundingMode.DOWN).longValue();
            if (posibles < minimo) {
                minimo = posibles;
                limitante = linea.getInsumo().getNombre();
            }
        }
        return new DisponibilidadResponse(producto.getId(), producto.getNombre(),
                minimo == Long.MAX_VALUE ? 0 : minimo, limitante);
    }

    private List<LineaReceta> construirReceta(List<LineaRecetaRequest> lineas) {
        return lineas.stream().map(l -> {
            Insumo insumo = insumos.findById(l.insumoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Insumo", l.insumoId()));
            if (!insumo.isActivo()) {
                throw new ReglaNegocioException("El insumo " + insumo.getNombre() + " está inactivo.");
            }
            return new LineaReceta(insumo, l.cantidadPorUnidad());
        }).toList();
    }

    private Producto buscar(Long id) {
        return productos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }
}
