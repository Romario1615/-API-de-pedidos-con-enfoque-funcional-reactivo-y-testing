package ec.edu.espe.pedidos.controller;

import ec.edu.espe.pedidos.model.Pedido;
import java.util.List;
import ec.edu.espe.pedidos.service.PedidoService;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Capa HTTP: solo traduce rutas a llamadas del servicio y devuelve los Publisher sin bloquear. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Flux<Pedido> listarTodos() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> listarAprobados() {
        return pedidoService.listarAprobados();
    }

    @GetMapping("/clientes-aprobados")
    public Mono<List<String>> clientesAprobados() {
        return pedidoService.clientesAprobados();
    }

    @GetMapping("/estado")
    public Mono<String> estado() {
        return pedidoService.estado();
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Pedido>> eventos() {
        return pedidoService.eventos()
                .map(pedido -> ServerSentEvent.<Pedido>builder()
                        .id(String.valueOf(pedido.id()))
                        .event("pedido")
                        .data(pedido)
                        .build());
    }

    @GetMapping("/{id}")
    public Mono<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id);
    }
}
