package co.pizzadiana.api.domain.exception;

/**
 * Excepciones del negocio. Cada una se traduce a un código HTTP en el GlobalExceptionHandler,
 * así los servicios no dependen de la capa web.
 */
public final class Excepciones {

    private Excepciones() {
    }

    /** 404: el recurso pedido no existe. */
    public static class RecursoNoEncontradoException extends RuntimeException {
        public RecursoNoEncontradoException(String recurso, Long id) {
            super(recurso + " con id " + id + " no existe.");
        }
    }

    /** 409: ya existe un recurso con ese dato único. */
    public static class RecursoDuplicadoException extends RuntimeException {
        public RecursoDuplicadoException(String mensaje) {
            super(mensaje);
        }
    }

    /** 422: la operación viola una regla de negocio. */
    public static class ReglaNegocioException extends RuntimeException {
        public ReglaNegocioException(String mensaje) {
            super(mensaje);
        }
    }

    /** 409: no hay inventario suficiente para la venta (RN-02). */
    public static class StockInsuficienteException extends ReglaNegocioException {
        public StockInsuficienteException(String mensaje) {
            super(mensaje);
        }
    }
}
