package ec.edu.espe.pedidos.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

/** Convierte la señal de error del flujo en una respuesta HTTP 404 con cuerpo JSON. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(PedidoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> pedidoNoEncontrado(PedidoNoEncontradoException ex,
                                                                  ServerWebExchange exchange) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("timestamp", Instant.now().toString());
        cuerpo.put("status", HttpStatus.NOT_FOUND.value());
        cuerpo.put("error", "Not Found");
        cuerpo.put("mensaje", ex.getMessage());
        cuerpo.put("ruta", exchange.getRequest().getPath().value());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cuerpo);
    }
}
