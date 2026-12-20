package ec.edu.espe.pedidos.config;

import ec.edu.espe.pedidos.model.Pedido;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Datos de ejemplo en memoria (no se usa base de datos).
 * Cumple el caso: dos clientes repetidos, tres o más aprobados, un total igual a 100 y uno menor a 100.
 */
@Configuration
public class DatosPedidosConfig {

    @Bean
    public List<Pedido> pedidosEnMemoria() {
        return List.of(
                new Pedido(1L, "Ana Torres", 150.50, Pedido.APROBADO),
                new Pedido(2L, "Luis Perez", 100.00, Pedido.APROBADO),
                new Pedido(3L, "Ana Torres", 85.00, Pedido.PENDIENTE),
                new Pedido(4L, "Carla Mena", 230.00, Pedido.APROBADO),
                new Pedido(5L, "Luis Perez", 320.75, Pedido.PENDIENTE),
                new Pedido(6L, "Bruno Diaz", 60.00, Pedido.APROBADO),
                new Pedido(7L, "Ana Torres", 210.00, Pedido.APROBADO));
    }
}
