package ec.edu.espe.pedidos.service;

import static org.assertj.core.api.Assertions.assertThat;

import ec.edu.espe.pedidos.exception.PedidoNoEncontradoException;
import ec.edu.espe.pedidos.model.Pedido;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

/**
 * Pruebas unitarias del servicio. No se levanta Spring ni HTTP: el servicio se crea con new
 * y recibe sus datos por constructor. Cada prueba sigue el patrón Arrange - Act - Assert.
 */
@DisplayName("PedidoService - pruebas unitarias")
class PedidoServiceTest {

    private List<Pedido> datos;
    private PedidoService service;

    @BeforeEach
    void prepararDatos() {
        datos = new ArrayList<>(List.of(
                new Pedido(1L, "Ana Torres", 150.50, Pedido.APROBADO),
                new Pedido(2L, "Luis Perez", 100.00, Pedido.APROBADO),
                new Pedido(3L, "Ana Torres", 85.00, Pedido.PENDIENTE),
                new Pedido(4L, "Carla Mena", 230.00, Pedido.APROBADO),
                new Pedido(5L, "Luis Perez", 320.75, Pedido.PENDIENTE),
                new Pedido(6L, "Bruno Diaz", 60.00, Pedido.APROBADO),
                new Pedido(7L, "Ana Torres", 210.00, Pedido.APROBADO)));
        service = new PedidoService(datos, Duration.ofMillis(10));
    }

    @Test
    @DisplayName("a) Filtra solo pedidos APROBADOS con total >= 100")
    void filtraAprobadosDesde100() {
        // Arrange: los datos de prueba tienen 4 pedidos aprobados con total >= 100 (ids 1, 2, 4 y 7)

        // Act
        var resultado = service.listarAprobados();

        // Assert
        StepVerifier.create(resultado)
                .recordWith(ArrayList::new)
                .expectNextCount(4)
                .consumeRecordedWith(pedidos -> assertThat(pedidos)
                        .allMatch(p -> p.estado().equals(Pedido.APROBADO) && p.total() >= 100)
                        .extracting(Pedido::id)
                        .containsExactlyInAnyOrder(1L, 2L, 4L, 7L))
                .verifyComplete();
    }

    @Test
    @DisplayName("b) Excluye un pedido PENDIENTE aunque su total sea mayor a 100")
    void excluyePedidoPendiente() {
        // Arrange
        Long idPendiente = 5L; // Luis Perez, 320.75, PENDIENTE

        // Act
        var resultado = service.listarAprobados().map(Pedido::id).collectList();

        // Assert
        StepVerifier.create(resultado)
                .assertNext(ids -> assertThat(ids).doesNotContain(idPendiente))
                .verifyComplete();
    }

    @Test
    @DisplayName("c) Ordena alfabéticamente y elimina nombres duplicados")
    void ordenaYEliminaDuplicados() {
        // Arrange: Ana Torres aparece en dos pedidos aprobados >= 100 (ids 1 y 7)

        // Act
        List<String> clientes = service.clientesAprobadosOrdenados();

        // Assert
        assertThat(clientes).containsExactly("ANA TORRES", "CARLA MENA", "LUIS PEREZ");
    }

    @Test
    @DisplayName("d) Un id inexistente termina el Mono con PedidoNoEncontradoException")
    void idInexistenteEmiteError() {
        // Arrange
        Long idInexistente = 99L;

        // Act
        var resultado = service.buscarPorId(idInexistente);

        // Assert
        StepVerifier.create(resultado)
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOf(PedidoNoEncontradoException.class)
                        .hasMessage("No existe un pedido con id 99"))
                .verify();
    }

    @Test
    @DisplayName("Un id existente emite exactamente ese pedido y completa")
    void idExistenteEmitePedido() {
        // Arrange
        Long id = 4L;

        // Act
        var resultado = service.buscarPorId(id);

        // Assert
        StepVerifier.create(resultado)
                .assertNext(p -> assertThat(p.cliente()).isEqualTo("Carla Mena"))
                .verifyComplete();
    }

    @Test
    @DisplayName("El procesamiento con Streams no modifica la colección original")
    void noModificaLaColeccionOriginal() {
        // Arrange
        List<Pedido> copiaAntes = List.copyOf(datos);

        // Act
        service.clientesAprobadosOrdenados();
        datos.clear(); // cambiar la lista externa tampoco afecta al servicio

        // Assert
        assertThat(copiaAntes).hasSize(7);
        StepVerifier.create(service.listarTodos()).expectNextCount(7).verifyComplete();
    }

    @Test
    @DisplayName("Los eventos se emiten uno por pedido y luego el flujo completa")
    void eventosEmiteTodosLosPedidos() {
        // Arrange: el servicio de prueba usa un intervalo de 10 ms

        // Act
        var resultado = service.eventos().map(Pedido::id);

        // Assert
        StepVerifier.create(resultado)
                .expectNext(1L, 2L, 3L, 4L, 5L, 6L, 7L)
                .verifyComplete();
    }
}
