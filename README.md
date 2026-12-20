# API reactiva de pedidos: programación funcional, reactiva y pruebas

Taller individual 2.1 de Programación Avanzada (NRC 36759, Universidad de las Fuerzas Armadas ESPE).

Una tienda necesita consultar pedidos que se guardan temporalmente en memoria, sin base de datos. Esta API resuelve ese caso con
Spring Boot y Spring WebFlux, y junta en un mismo proyecto los tres temas de la Unidad 2:

- **Programación funcional:** expresiones lambda, `Predicate`, `Function`, `Consumer`, `Supplier` y Streams API.
- **Programación reactiva:** `Mono`, `Flux` y un flujo Server-Sent Events con `delayElements`, sin llamadas bloqueantes.
- **Pruebas de software:** pruebas unitarias con JUnit (patrón Arrange–Act–Assert y `StepVerifier`) y pruebas de integración HTTP
  con `WebTestClient`.

## Tecnologías

| Componente | Versión |
|---|---|
| Java (Eclipse Temurin) | 21 |
| Spring Boot | 4.2.1 |
| Spring Reactive Web (WebFlux) sobre Netty | incluida en Spring Boot |
| Project Reactor y reactor-test | 3.9 |
| JUnit Jupiter, AssertJ | incluidos en `spring-boot-starter-webflux-test` |
| Maven Wrapper | `mvnw` / `mvnw.cmd` |

El proyecto **no** usa Spring Web MVC ni base de datos.

## Estructura

```
src/main/java/ec/edu/espe/pedidos
├── ApiPedidosReactivaApplication.java   clase principal
├── model/Pedido.java                    modelo (record: id, cliente, total, estado)
├── config/DatosPedidosConfig.java       siete pedidos en memoria (List inmutable)
├── funcional/ReglasPedido.java          Predicate, Function, Consumer y Supplier
├── service/PedidoService.java           Streams API y flujos Mono/Flux
├── controller/PedidoController.java     endpoints HTTP
└── exception/                           PedidoNoEncontradoException y ManejadorErrores (404)

src/test/java/ec/edu/espe/pedidos
├── service/PedidoServiceTest.java                    7 pruebas unitarias (AAA + StepVerifier)
├── funcional/ReglasPedidoTest.java                   5 pruebas de las interfaces funcionales
├── controller/PedidoControllerIntegrationTest.java   6 pruebas de integración con WebTestClient
└── ApiPedidosReactivaApplicationTests.java           carga del contexto
```

Las capas solo se comunican hacia abajo: el controlador recibe la petición y delega en `PedidoService`, que trabaja con la lista
en memoria. Las dependencias se inyectan por constructor.

## Datos en memoria

| id | cliente | total | estado |
|---|---|---|---|
| 1 | Ana Torres | 150.50 | APROBADO |
| 2 | Luis Perez | 100.00 | APROBADO |
| 3 | Ana Torres | 85.00 | PENDIENTE |
| 4 | Carla Mena | 230.00 | APROBADO |
| 5 | Luis Perez | 320.75 | PENDIENTE |
| 6 | Bruno Diaz | 60.00 | APROBADO |
| 7 | Ana Torres | 210.00 | APROBADO |

Incluye clientes repetidos, varios aprobados, un total exactamente igual a 100 y totales menores a 100.

## Endpoints

| Método y ruta | Tipo | Respuesta |
|---|---|---|
| `GET /api/pedidos` | `Flux<Pedido>` | 200 con los siete pedidos |
| `GET /api/pedidos/aprobados` | `Flux<Pedido>` | 200 con los pedidos APROBADOS y total >= 100 (ids 4, 7, 1, 2) |
| `GET /api/pedidos/{id}` | `Mono<Pedido>` | 200 con el pedido, o 404 con un cuerpo JSON si no existe |
| `GET /api/pedidos/clientes-aprobados` | `Mono<List<String>>` | 200 con `["ANA TORRES","CARLA MENA","LUIS PEREZ"]` |
| `GET /api/pedidos/estado` | `Mono<String>` | 200 con el mensaje del `Supplier` |
| `GET /api/pedidos/eventos` | `Flux<ServerSentEvent<Pedido>>` | `text/event-stream`, un evento por segundo (7 eventos) |

## Cómo ejecutar

Requisito: JDK 17 o 21 en `JAVA_HOME`.

```powershell
.\mvnw.cmd spring-boot:run
```

En otra terminal:

```powershell
curl.exe http://localhost:8080/api/pedidos
curl.exe http://localhost:8080/api/pedidos/aprobados
curl.exe http://localhost:8080/api/pedidos/2
curl.exe -i http://localhost:8080/api/pedidos/99
curl.exe http://localhost:8080/api/pedidos/clientes-aprobados
curl.exe -N http://localhost:8080/api/pedidos/eventos
```

## Pruebas

```powershell
.\mvnw.cmd test
```

Resultado esperado: `Tests run: 19, Failures: 0, Errors: 0`.

| Clase | Nivel | Qué comprueba |
|---|---|---|
| `PedidoServiceTest` | Unitaria | a) filtrado de aprobados >= 100, b) exclusión de un pendiente, c) orden y nombres sin duplicados, d) id inexistente, id existente, colección original sin cambios y eventos |
| `ReglasPedidoTest` | Unitaria | El `Predicate` en el límite de 100 y los casos pendientes; la `Function` y el `Supplier` |
| `PedidoControllerIntegrationTest` | Integración | `/aprobados` 200, `/{id}` inexistente 404, `/{id}` existente 200, listado completo, clientes aprobados y al menos 5 eventos SSE |

Las pruebas unitarias crean el servicio con `new PedidoService(datos, Duration.ofMillis(10))`, sin Spring ni HTTP. Las de
integración levantan la aplicación en un puerto aleatorio y hacen peticiones reales con `WebTestClient`.

## Autor

Romario Javier Alban Moreta, Programación Avanzada, NRC 36759.
