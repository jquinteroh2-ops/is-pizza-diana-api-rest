package co.pizzadiana.api.service;

import co.pizzadiana.api.dto.ProductoDtos.ActualizarProductoRequest;
import co.pizzadiana.api.dto.ProductoDtos.CrearProductoRequest;
import co.pizzadiana.api.dto.ProductoDtos.DisponibilidadResponse;
import co.pizzadiana.api.dto.ProductoDtos.ProductoResponse;
import java.util.List;

/** Gestión de productos del menú y de sus recetas. */
public interface ProductoService {

    ProductoResponse crear(CrearProductoRequest request);

    List<ProductoResponse> listar();

    ProductoResponse obtener(Long id);

    ProductoResponse actualizar(Long id, ActualizarProductoRequest request);

    void desactivar(Long id);

    DisponibilidadResponse disponibilidad(Long id);
}
