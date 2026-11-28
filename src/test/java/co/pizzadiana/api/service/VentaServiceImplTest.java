package co.pizzadiana.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import co.pizzadiana.api.domain.exception.Excepciones.RecursoNoEncontradoException;
import co.pizzadiana.api.domain.exception.Excepciones.StockInsuficienteException;
import co.pizzadiana.api.domain.model.Enums.TipoMovimiento;
import co.pizzadiana.api.domain.model.Enums.UnidadMedida;
import co.pizzadiana.api.domain.model.Insumo;
import co.pizzadiana.api.domain.model.LineaReceta;
import co.pizzadiana.api.domain.model.Producto;
import co.pizzadiana.api.dto.VentaDtos.ItemVentaRequest;
import co.pizzadiana.api.dto.VentaDtos.RegistrarVentaRequest;
import co.pizzadiana.api.dto.VentaDtos.VentaResponse;
import co.pizzadiana.api.mapper.DtoMapper;
import co.pizzadiana.api.repository.InsumoRepository;
import co.pizzadiana.api.repository.ProductoRepository;
import co.pizzadiana.api.repository.VentaRepository;
import co.pizzadiana.api.service.impl.VentaServiceImpl;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/** Pruebas unitarias del servicio de ventas con Mockito: los repositorios son dobles de prueba. */
@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock VentaRepository ventas;
    @Mock ProductoRepository productos;
    @Mock InsumoRepository insumos;
    @Mock InventarioService inventario;

    VentaServiceImpl servicio;
    Insumo queso;
    Producto pizza;

    @BeforeEach
    void preparar() {
        servicio = new VentaServiceImpl(ventas, productos, insumos, inventario, new DtoMapper());
        queso = new Insumo("Queso mozzarella", "Lácteos", UnidadMedida.GRAMO, BigDecimal.valueOf(100));
        ReflectionTestUtils.setField(queso, "id", 1L);
        queso.ingresar(BigDecimal.valueOf(400));
        pizza = new Producto("Pizza Hawaiana", "Pizzas", BigDecimal.valueOf(32000));
        ReflectionTestUtils.setField(pizza, "id", 10L);
        pizza.definirReceta(List.of(new LineaReceta(queso, BigDecimal.valueOf(150))));
    }

    @Test
    @DisplayName("RN-02: registrar una venta descuenta los insumos de la receta multiplicados por la cantidad")
    void registraYDescuenta() {
        when(productos.findById(10L)).thenReturn(Optional.of(pizza));
        when(insumos.findByIdParaActualizar(1L)).thenReturn(Optional.of(queso));

        VentaResponse r = servicio.registrar(new RegistrarVentaRequest("Caja 1", List.of(new ItemVentaRequest(10L, 2))));

        assertThat(r.total()).isEqualByComparingTo("64000");
        verify(ventas).save(any());
        verify(inventario).aplicarMovimiento(eq(queso), eq(TipoMovimiento.VENTA),
                argThat(c -> c.compareTo(BigDecimal.valueOf(300)) == 0), any(), any());
    }

    @Test
    @DisplayName("RN-02: si un insumo no alcanza, se rechaza TODA la venta y no se guarda nada")
    void stockInsuficiente() {
        when(productos.findById(10L)).thenReturn(Optional.of(pizza));
        when(insumos.findByIdParaActualizar(1L)).thenReturn(Optional.of(queso));

        assertThatThrownBy(() -> servicio.registrar(
                new RegistrarVentaRequest("Caja 1", List.of(new ItemVentaRequest(10L, 3)))))  // 450 g > 400 g
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("Queso mozzarella");

        verify(ventas, never()).save(any());
        verifyNoInteractions(inventario);
    }

    @Test
    @DisplayName("El mismo producto repetido en la petición se agrupa en una sola línea")
    void agrupaProductos() {
        when(productos.findById(10L)).thenReturn(Optional.of(pizza));
        when(insumos.findByIdParaActualizar(1L)).thenReturn(Optional.of(queso));

        VentaResponse r = servicio.registrar(new RegistrarVentaRequest("Caja 1",
                List.of(new ItemVentaRequest(10L, 1), new ItemVentaRequest(10L, 1))));

        assertThat(r.detalles()).hasSize(1);
        assertThat(r.detalles().get(0).cantidad()).isEqualTo(2);
    }

    @Test
    @DisplayName("Vender un producto que no existe responde 'no encontrado'")
    void productoInexistente() {
        when(productos.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.registrar(
                new RegistrarVentaRequest("Caja 1", List.of(new ItemVentaRequest(99L, 1)))))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
