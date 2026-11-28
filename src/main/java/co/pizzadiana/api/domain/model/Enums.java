package co.pizzadiana.api.domain.model;

/** Contenedor de los enumerados del dominio (cada uno es público y se usa como tipo independiente). */
public final class Enums {

    private Enums() {
    }

    /** Unidad base en la que se cuenta un insumo. */
    public enum UnidadMedida { GRAMO, MILILITRO, UNIDAD }

    /** Estado de una venta. */
    public enum EstadoVenta { CONFIRMADA, ANULADA }

    /** Tipo de movimiento del kardex de inventario. */
    public enum TipoMovimiento { INICIAL, ENTRADA, VENTA, ANULACION, AJUSTE }
}
