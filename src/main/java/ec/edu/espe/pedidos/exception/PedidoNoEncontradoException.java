package ec.edu.espe.pedidos.exception;

/** Se emite como señal de error en el Mono cuando el id no existe. */
public class PedidoNoEncontradoException extends RuntimeException {

    public PedidoNoEncontradoException(Long id) {
        super("No existe un pedido con id " + id);
    }
}
