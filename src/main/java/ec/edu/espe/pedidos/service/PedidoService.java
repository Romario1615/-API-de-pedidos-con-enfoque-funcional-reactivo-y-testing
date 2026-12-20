package ec.edu.espe.pedidos.service;

import static ec.edu.espe.pedidos.funcional.ReglasPedido.APROBADO_DESDE_100;
import static ec.edu.espe.pedidos.funcional.ReglasPedido.CLIENTE_EN_MAYUSCULAS;
import static ec.edu.espe.pedidos.funcional.ReglasPedido.MENSAJE_ESTADO;
import static ec.edu.espe.pedidos.funcional.ReglasPedido.MOSTRAR_RESUMEN;

import ec.edu.espe.pedidos.exception.PedidoNoEncontradoException;
import ec.edu.espe.pedidos.model.Pedido;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Lógica de pedidos: Streams API para el cálculo funcional y Mono/Flux para las respuestas reactivas.
 * No usa Thread.sleep(), block() ni subscribe(): quien se suscribe es WebFlux al atender la petición.
 */
@Service
public class PedidoService {

    private final List<Pedido> pedidos;
    private final Duration intervaloEventos;

    /** Constructor que usa Spring (inyección por constructor); hay dos, por eso se marca con @Autowired. */
    @Autowired
    public PedidoService(List<Pedido> pedidosEnMemoria) {
        this(pedidosEnMemoria, Duration.ofSeconds(1));
    }

    /** Constructor para pruebas: permite acortar el intervalo de los eventos. */
    public PedidoService(List<Pedido> pedidosEnMemoria, Duration intervaloEventos) {
        this.pedidos = List.copyOf(Objects.requireNonNull(pedidosEnMemoria));
        this.intervaloEventos = intervaloEventos;
    }

    /**
     * Streams API: clientes con pedidos APROBADOS y total >= 100, en mayúsculas, sin duplicados y en orden
     * alfabético. filter, map, distinct y sorted son operaciones intermedias; toList() es la operación terminal.
     * La lista original no se modifica.
     */
    public List<String> clientesAprobadosOrdenados() {
        return pedidos.stream()
                .filter(APROBADO_DESDE_100)
                .map(CLIENTE_EN_MAYUSCULAS)
                .distinct()
                .sorted()
                .toList();
    }

    public Flux<Pedido> listarTodos() {
        return Flux.fromIterable(pedidos);
    }

    public Flux<Pedido> listarAprobados() {
        return Flux.fromIterable(pedidos)
                .filter(APROBADO_DESDE_100)
                .sort(Comparator.comparing(Pedido::total).reversed());
    }

    public Mono<Pedido> buscarPorId(Long id) {
        return Flux.fromIterable(pedidos)
                .filter(pedido -> pedido.id().equals(id))
                .next()
                .switchIfEmpty(Mono.error(() -> new PedidoNoEncontradoException(id)));
    }

    /** Envuelve el resultado del Stream en un Mono; el cálculo se hace al suscribirse, no al llamar al método. */
    public Mono<List<String>> clientesAprobados() {
        return Mono.fromSupplier(this::clientesAprobadosOrdenados);
    }

    /** Un evento por pedido, separado por un intervalo no bloqueante (temporizador de Reactor). */
    public Flux<Pedido> eventos() {
        return Flux.fromIterable(pedidos)
                .delayElements(intervaloEventos)
                .doOnNext(MOSTRAR_RESUMEN);
    }

    public Mono<String> estado() {
        return Mono.fromSupplier(MENSAJE_ESTADO);
    }
}
