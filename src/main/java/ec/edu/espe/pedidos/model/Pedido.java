package ec.edu.espe.pedidos.model;

/**
 * Pedido registrado en memoria.
 * Es un record: inmutable, con constructor, getters, equals, hashCode y toString generados.
 *
 * @param id      identificador del pedido
 * @param cliente nombre del cliente
 * @param total   monto total del pedido
 * @param estado  APROBADO o PENDIENTE
 */
public record Pedido(Long id, String cliente, double total, String estado) {

    public static final String APROBADO = "APROBADO";
    public static final String PENDIENTE = "PENDIENTE";
}
