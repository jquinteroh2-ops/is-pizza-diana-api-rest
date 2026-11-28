# API REST Pizza Diana — Inventario y ventas (Spring Boot)

Trabajo colaborativo contextualizado (Parcial final) · **Ingeniería de Software** · Universidad de Cartagena (CTEV) · Grupo IX24452-750-A1

| Integrante | Código |
|---|---|
| Jose Antonio Quintero Herrera | 7502510055 |
| Miguel Antonio Lara Vásquez | 7502510046 |

**Empresa real:** Pizza Diana, pizzería de barrio en Cartagena. Hoy lleva el inventario en hojas de papel: no sabe cuánto
queso o harina le queda, se queda sin insumos en plena venta y no puede explicar las diferencias al cerrar.
**Solución:** un microservicio REST (JSON) que controla los insumos, las recetas de cada producto y las ventas.
Cada venta descuenta los insumos según la receta y cada anulación los devuelve, todo con historial (kardex).

| | |
|---|---|
| Lenguaje / framework | Java 21 · Spring Boot 3.3.5 (Web, Data JPA, Validation, Actuator) |
| Base de datos | PostgreSQL 17 (H2 en memoria solo para pruebas) |
| Documentación | OpenAPI/Swagger en **http://localhost:8080/swagger-ui.html** |
| Pruebas | JUnit 5, Mockito, MockMvc, AssertJ, JaCoCo — **21 pruebas** |
| Despliegue | Docker (Dockerfile multi-etapa + docker compose) |
| Pruebas funcionales | Postman — `postman/Pizza-Diana-API.postman_collection.json` (31 peticiones, 41 aserciones) |
| Metodología | Scrum (3 sprints de una semana) |

## Documentación del proyecto

- Documento completo (problemática, requisitos, Scrum, casos de uso, ER, arquitectura, componentes, despliegue, pruebas, manual de usuario): [`docs/Documento-Trabajo-Colaborativo-IS-Pizza-Diana.pdf`](docs/Documento-Trabajo-Colaborativo-IS-Pizza-Diana.pdf)
- Diagramas: [`docs/diagramas/`](docs/diagramas/)

## Ejecutar con Docker

```bash
docker compose up --build
```

Levanta **PostgreSQL** (puerto 5433 del equipo) y la **API** (puerto 8080) y carga un catálogo de ejemplo
(10 insumos y 4 productos). Swagger: http://localhost:8080/swagger-ui.html · Salud: http://localhost:8080/actuator/health

## Ejecutar las pruebas

```bash
mvn test            # 21 pruebas; el reporte de cobertura queda en target/site/jacoco/index.html
```

## Arquitectura en capas

```
controller  →  service (interfaces)  →  service/impl  →  repository (Spring Data)  →  PostgreSQL
   ↑ DTO (records) + mapper                 ↓ reglas de negocio en domain/model (entidades)
config: GlobalExceptionHandler (errores JSON), OpenApiConfig, DatosIniciales
```

```
src/main/java/co/pizzadiana/api/
├── controller/        InsumoController, ProductoController, VentaController
├── service/           InsumoService, InventarioService, ProductoService, VentaService   (interfaces)
│   └── impl/          implementaciones (@Service, @Transactional)
├── repository/        InsumoRepository, ProductoRepository, VentaRepository, MovimientoInventarioRepository
├── domain/model/      Insumo, Producto, LineaReceta, Venta, DetalleVenta, MovimientoInventario, Enums
├── domain/exception/  RecursoNoEncontrado, RecursoDuplicado, ReglaNegocio, StockInsuficiente
├── dto/               records de request/response con Bean Validation
├── mapper/            DtoMapper (entidad → DTO)
└── config/            GlobalExceptionHandler, OpenApiConfig, DatosIniciales
```

**SOLID:** cada servicio tiene una sola responsabilidad (catálogo de insumos ≠ movimientos de stock ≠ ventas);
los controladores y servicios dependen de **interfaces** inyectadas por constructor; las reglas que protegen el
estado (stock no negativo, anular una vez) viven en las entidades, así ningún servicio las puede saltar.

## Reglas de negocio

| Id | Regla | Respuesta |
|---|---|---|
| RN-01 | El stock de un insumo nunca queda negativo | 409 |
| RN-02 | Una venta descuenta los insumos (receta × cantidad) en una sola transacción; si uno no alcanza se rechaza toda la venta | 409 |
| RN-03 | Una venta se anula una sola vez, con motivo (≥ 5 caracteres), y se devuelven los insumos | 422 |
| RN-04 | Un insumo está en alerta cuando su cantidad ≤ stock mínimo | `GET /insumos/alertas` |
| RN-05 | Un producto sin receta o inactivo no se puede vender | 422 |
| RN-06 | Nombres de insumo y de producto únicos | 409 |
| RN-07 | Todo cambio de stock queda en el kardex | `GET /insumos/{id}/movimientos` |
| RN-08 | Las entradas de mercancía deben ser mayores que cero | 400 |
| RN-09 | Disponibilidad = mínimo de (stock / cantidad por unidad) entre los insumos de la receta | `GET /productos/{id}/disponibilidad` |

## Endpoints (`/api/v1`)

| Método | Ruta | Descripción |
|---|---|---|
| POST · GET | `/insumos` | Crear insumo (con cantidad inicial) · listar activos |
| GET · PUT · DELETE | `/insumos/{id}` | Consultar · actualizar · desactivar (borrado lógico) |
| POST | `/insumos/{id}/entradas` | Entrada de mercancía |
| POST | `/insumos/{id}/ajustes` | Ajuste por conteo físico |
| GET | `/insumos/{id}/movimientos` | Kardex |
| GET | `/insumos/alertas` | Insumos con stock bajo |
| POST · GET | `/productos` | Crear producto con receta · listar |
| GET · PUT · DELETE | `/productos/{id}` | Consultar · actualizar producto y receta · desactivar |
| GET | `/productos/{id}/disponibilidad` | Unidades que se pueden preparar |
| POST · GET | `/ventas` (`?fecha=AAAA-MM-DD`) | Registrar venta · ventas del día |
| GET | `/ventas/{id}` | Consultar venta |
| POST | `/ventas/{id}/anulacion` | Anular venta |
| GET | `/ventas/resumen` (`?fecha=`) | Total vendido y productos más vendidos |

Errores en formato único: `{"status", "error", "mensaje", "ruta", "fecha", "detalles"}`.

## Ejemplo: registrar una venta

```http
POST /api/v1/ventas
{ "cajero": "Caja 1 - Diana", "items": [ { "productoId": 1, "cantidad": 2 } ] }
```
Respuesta `201 Created` con el total; el stock de harina, salsa, queso, caja e ingredientes baja según la receta.
