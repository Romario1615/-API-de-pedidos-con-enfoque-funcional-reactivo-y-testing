package ec.edu.espe.pedidos.controller;

import static org.assertj.core.api.Assertions.assertThat;

import ec.edu.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

/**
 * Pruebas de integración HTTP: se levanta la aplicación completa en un puerto aleatorio (Netty)
 * y WebTestClient hace peticiones reales que pasan por controlador, servicio y manejador de errores.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@DisplayName("PedidoController - pruebas de integración con WebTestClient")
class PedidoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("GET /api/pedidos/aprobados responde 200 solo con APROBADOS >= 100")
    void aprobadosResponde200() {
        webTestClient.get().uri("/api/pedidos/aprobados")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBodyList(Pedido.class)
                .hasSize(4)
                .value(lista -> assertThat(lista)
                        .allMatch(p -> p.estado().equals("APROBADO") && p.total() >= 100));
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} inexistente responde 404 con cuerpo JSON")
    void idInexistenteResponde404() {
        webTestClient.get().uri("/api/pedidos/{id}", 99)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.mensaje").isEqualTo("No existe un pedido con id 99")
                .jsonPath("$.ruta").isEqualTo("/api/pedidos/99");
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} existente responde 200 con el pedido")
    void idExistenteResponde200() {
        webTestClient.get().uri("/api/pedidos/{id}", 2)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(2)
                .jsonPath("$.cliente").isEqualTo("Luis Perez")
                .jsonPath("$.total").isEqualTo(100.0);
    }

    @Test
    @DisplayName("GET /api/pedidos responde 200 con los siete pedidos")
    void listarTodosResponde200() {
        webTestClient.get().uri("/api/pedidos")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Pedido.class)
                .hasSize(7);
    }

    @Test
    @DisplayName("GET /api/pedidos/clientes-aprobados responde la lista ordenada y sin duplicados")
    void clientesAprobadosOrdenados() {
        webTestClient.get().uri("/api/pedidos/clientes-aprobados")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(3)
                .jsonPath("$[0]").isEqualTo("ANA TORRES")
                .jsonPath("$[2]").isEqualTo("LUIS PEREZ");
    }

    @Test
    @DisplayName("GET /api/pedidos/eventos emite al menos 5 eventos SSE")
    void eventosSse() {
        var cuerpo = webTestClient.get().uri("/api/pedidos/eventos")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(new ParameterizedTypeReference<ServerSentEvent<Pedido>>() { })
                .getResponseBody();

        StepVerifier.create(cuerpo.take(5))
                .expectNextMatches(evento -> "1".equals(evento.id()) && "pedido".equals(evento.event()))
                .expectNextCount(4)
                .verifyComplete();
    }
}
