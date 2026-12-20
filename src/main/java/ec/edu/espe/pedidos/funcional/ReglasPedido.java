package ec.edu.espe.pedidos.funcional;

import ec.edu.espe.pedidos.model.Pedido;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reglas del negocio expresadas con interfaces funcionales y expresiones lambda.
 */
public final class ReglasPedido {

    private static final Logger log = LoggerFactory.getLogger(ReglasPedido.class);

    public static final double MONTO_MINIMO = 100.0;

    /** Predicate: devuelve true o false, por eso sirve como condición de filter(). */
    public static final Predicate<Pedido> ES_APROBADO = pedido -> Pedido.APROBADO.equals(pedido.estado());

    public static final Predicate<Pedido> TOTAL_MINIMO = pedido -> pedido.total() >= MONTO_MINIMO;

    /** Pedidos APROBADOS con total >= 100, construido componiendo dos predicados con and(). */
    public static final Predicate<Pedido> APROBADO_DESDE_100 = ES_APROBADO.and(TOTAL_MINIMO);

    /** Function: transforma un Pedido en otro tipo (String); se usa en map(). */
    public static final Function<Pedido, String> CLIENTE_EN_MAYUSCULAS = pedido -> pedido.cliente().toUpperCase();

    /** Consumer: recibe un pedido y produce un efecto (registro en consola), no devuelve nada. */
    public static final Consumer<Pedido> MOSTRAR_RESUMEN = pedido ->
            log.info("Pedido #{} | {} | {} | {}", pedido.id(), pedido.cliente(),
                    String.format("%.2f", pedido.total()), pedido.estado());

    /** Supplier: no recibe nada y entrega un valor bajo demanda. */
    public static final Supplier<String> MENSAJE_ESTADO = () -> "API de pedidos reactiva en funcionamiento";

    private ReglasPedido() {
    }
}
