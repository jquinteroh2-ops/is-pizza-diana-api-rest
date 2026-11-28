package co.pizzadiana.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import co.pizzadiana.api.domain.exception.Excepciones.RecursoDuplicadoException;
import co.pizzadiana.api.domain.exception.Excepciones.RecursoNoEncontradoException;
import co.pizzadiana.api.domain.model.Enums.UnidadMedida;
import co.pizzadiana.api.domain.model.MovimientoInventario;
import co.pizzadiana.api.dto.InsumoDtos.CrearInsumoRequest;
import co.pizzadiana.api.dto.InsumoDtos.InsumoResponse;
import co.pizzadiana.api.mapper.DtoMapper;
import co.pizzadiana.api.repository.InsumoRepository;
import co.pizzadiana.api.repository.MovimientoInventarioRepository;
import co.pizzadiana.api.service.impl.InsumoServiceImpl;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InsumoServiceImplTest {

    @Mock InsumoRepository insumos;
    @Mock MovimientoInventarioRepository movimientos;
    @Spy DtoMapper mapper = new DtoMapper();
    @InjectMocks InsumoServiceImpl servicio;

    @Test
    @DisplayName("Crear un insumo con cantidad inicial deja un movimiento INICIAL en el kardex")
    void creaConMovimientoInicial() {
        when(insumos.existsByNombreIgnoreCase("Harina de trigo")).thenReturn(false);

        InsumoResponse r = servicio.crear(new CrearInsumoRequest("Harina de trigo", "Secos", UnidadMedida.GRAMO,
                BigDecimal.valueOf(25000), BigDecimal.valueOf(5000)));

        assertThat(r.cantidadActual()).isEqualByComparingTo("25000");
        assertThat(r.enAlerta()).isFalse();
        verify(insumos).save(any());
        verify(movimientos).save(any(MovimientoInventario.class));
    }

    @Test
    @DisplayName("RN-06: no se permiten dos insumos con el mismo nombre")
    void nombreDuplicado() {
        when(insumos.existsByNombreIgnoreCase("Queso")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(new CrearInsumoRequest("Queso", "Lácteos", UnidadMedida.GRAMO,
                BigDecimal.ZERO, BigDecimal.ZERO))).isInstanceOf(RecursoDuplicadoException.class);
        verify(insumos, never()).save(any());
    }

    @Test
    @DisplayName("Consultar un insumo inexistente lanza RecursoNoEncontrado")
    void inexistente() {
        when(insumos.findById(7L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.obtener(7L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
