# Prueba Técnica Backend — Microservicios (Java 21 + Spring Boot 3)

Solución compuesta por **dos microservicios** independientes — `products-service` y `inventory-service` — que se comunican vía HTTP siguiendo el estándar **JSON:API**. Incluye **Docker**, **Swagger/OpenAPI**, **API Key** entre servicios, **timeouts y reintentos**, **health checks**, **logs estructurados** y **pruebas** (unitarias e integración).

## Arquitectura (resumen)
- `products-service`: CRUD de `products` (id, nombre, precio) con paginación.
  - Expone endpoints públicos JSON:API y un endpoint interno `/internal/products/{id}` protegido por API Key para uso de `inventory-service`.
- `inventory-service`: administra `inventories` (`product_id`, `cantidad`).
  - Valida productos consultando `products-service` (JSON:API, API Key).
  - Actualiza cantidades tras compra y emite un evento simple (log en consola).
- Comunicación: HTTP JSON:API, API Key via header `X-API-KEY`.
- Resiliencia: `WebClient` con timeout + reintentos (`spring-retry`).
- DB: **H2 en memoria** para simplificar despliegue y aislamiento (justificación: permite entornos efímeros para pruebas y facilita la orquestación sin dependencias externas. Se incluyen propiedades para migrar fácilmente a PostgreSQL si se requiere).
- Observabilidad: `spring-boot-actuator` → `/actuator/health` y métricas básicas.

## Ejecutar con Docker
```bash
docker compose up --build
```

Servicios:
- Products: http://localhost:8080
  - Swagger: http://localhost:8080/swagger-ui.html
  - Health:  http://localhost:8080/actuator/health
- Inventory: http://localhost:8081
  - Swagger: http://localhost:8081/swagger-ui.html
  - Health:  http://localhost:8081/actuator/health

> La clave interna se define en `docker-compose.yml` y variables de entorno (`X-API-KEY`).

## Endpoints principales (JSON:API)
- `POST /products` — crear
- `GET /products/{id}` — obtener
- `PATCH /products/{id}` — actualizar
- `DELETE /products/{id}` — eliminar
- `GET /products?page[number]=1&page[size]=10` — paginar
- `GET /inventory/{productId}` — cantidad disponible
- `POST /inventory/{productId}/purchase` — `{ "quantity": N }`: descuenta stock y **emite evento** (log)

## Decisiones técnicas
- **JSON:API**: se devuelven envoltorios `data/type/id/attributes` y `errors` según la especificación.
- **In-memory H2**: acelera la entrega, elimina dependencias externas en 2 días de plazo; se deja template para cambiar a PostgreSQL.
- **Seguridad entre servicios**: filtro que valida `X-API-KEY` en endpoints internos.
- **Resiliencia**: `WebClient` con `setReadTimeout`, `setConnectTimeout` y `@Retryable` (exponiendo backoff).
- **Testing**: Unitarios (servicios y controladores) + 1 integración por microservicio con `@SpringBootTest`.

## Cómo correr local (sin Docker)
### Products
```bash
cd products-service
./mvnw spring-boot:run
```
### Inventory
```bash
cd inventory-service
./mvnw spring-boot:run
```

## Diagrama simple de interacción
```text
Client
  |               (JSON:API)
  |-----> products-service <--------------------.
  |        CRUD /products                       |
  |                                             |
  |               (X-API-KEY + JSON:API)        |
  '-----> inventory-service -----> (GET /internal/products/{id}) -> products-service
                      |                               |
                      '---- compra -> actualiza stock '---- valida producto
                            (log evento "InventoryChanged")
```

## Cobertura de pruebas
- Objetivo: 60–80% (mínimo de la prueba). Se incluyen tests de creación/actualización, comunicación y manejo de errores.

## Migración a PostgreSQL (opcional)
- Sustituir H2 por dependencia `postgresql` y configurar `spring.datasource.*` en `application-prod.yml`.
- Agregar servicio `postgres` en `docker-compose.yml` y variables `JDBC_URL` en ambos servicios.

---

© 2025 — Solución para prueba técnica.
