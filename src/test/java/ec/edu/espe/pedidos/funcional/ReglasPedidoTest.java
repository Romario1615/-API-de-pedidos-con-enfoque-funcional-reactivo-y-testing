package ec.edu.espe.pedidos.funcional;

import static org.assertj.core.api.Assertions.assertThat;

import ec.edu.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("ReglasPedido - interfaces funcionales")
class ReglasPedidoTest {

    @ParameterizedTest(name = "{0} con total {1} -> {2}")
    @CsvSource({
            "APROBADO, 100.00, true",
            "APROBADO, 99.99, false",
            "PENDIENTE, 150.00, false",
            "APROBADO, 230.00, true"
    })
    @DisplayName("El Predicate acepta APROBADO con total >= 100 (100 incluido)")
    void predicadoAprobadoDesde100(String estado, double total, boolean esperado) {
        // Arrange
        Pedido pedido = new Pedido(1L, "Cliente", total, estado);

        // Act
        boolean resultado = ReglasPedido.APROBADO_DESDE_100.test(pedido);

        // Assert
        assertThat(resultado).isEqualTo(esperado);
    }

    @Test
    @DisplayName("La Function devuelve el cliente en mayúsculas y el Supplier el mensaje de estado")
    void functionYSupplier() {
        // Arrange
        Pedido pedido = new Pedido(1L, "Carla Mena", 230.00, Pedido.APROBADO);

        // Act
        String cliente = ReglasPedido.CLIENTE_EN_MAYUSCULAS.apply(pedido);
        String mensaje = ReglasPedido.MENSAJE_ESTADO.get();

        // Assert
        assertThat(cliente).isEqualTo("CARLA MENA");
        assertThat(mensaje).isEqualTo("API de pedidos reactiva en funcionamiento");
    }
}
