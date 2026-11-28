package co.pizzadiana.api.service;

import co.pizzadiana.api.dto.InsumoDtos.ActualizarInsumoRequest;
import co.pizzadiana.api.dto.InsumoDtos.CrearInsumoRequest;
import co.pizzadiana.api.dto.InsumoDtos.InsumoResponse;
import java.util.List;

/** Gestión del catálogo de insumos (CRUD). Los cambios de stock están en {@link InventarioService}. */
public interface InsumoService {

    InsumoResponse crear(CrearInsumoRequest request);

    List<InsumoResponse> listar();

    InsumoResponse obtener(Long id);

    InsumoResponse actualizar(Long id, ActualizarInsumoRequest request);

    void desactivar(Long id);
}
