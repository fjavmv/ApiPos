# API POS

API REST para gestionar un punto de venta (POS): catálogo, inventario, clientes, caja,
ventas con pagos mixtos y reportes. Está pensada para que el backend sea fácil de entender,
probar y extender.

> **Estado:** MVP `v1.0.3-mvp` (API `1.0.2`) + cambio de efectivo. Esquema completo de 13 tablas de negocio y 9 migraciones de Liquibase.
>
> Historial de versiones: [`CHANGELOG.md`](CHANGELOG.md) ·
> Estado y pendientes: [`docs/estado-y-pendientes.md`](docs/estado-y-pendientes.md) ·
> Propuesta de frontend: [`docs/frontend-propuesta.md`](docs/frontend-propuesta.md)
> Documentación interactiva con **Scalar** en `/scalar` y documento OpenAPI en `/v3/api-docs`.

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 25 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security, Actuator) |
| Autenticación | JWT stateless (HS256) + BCrypt |
| Base de datos | PostgreSQL 16 |
| Migraciones | Liquibase |
| Documentación | springdoc-openapi + Scalar |
| Build | Maven Wrapper (`./mvnw`) |

---

## Índice

1. [¿Qué es este proyecto?](#1-qué-es-este-proyecto)
2. [Inicio rápido en 5 minutos](#2-inicio-rápido-en-5-minutos)
3. [Arquitectura explicada](#3-arquitectura-explicada)
4. [Configuración](#4-configuración)
5. [Modelo de datos](#5-modelo-de-datos)
6. [Seguridad y roles](#6-seguridad-y-roles)
7. [Flujo completo de una venta](#7-flujo-completo-de-una-venta)
8. [Referencia de endpoints](#8-referencia-de-endpoints)
9. [Datos de prueba](#9-datos-de-prueba)
10. [Pruebas](#10-pruebas)
11. [Solución de problemas](#11-solución-de-problemas)
12. [Convenciones y contribución](#12-convenciones-y-contribución)
13. [Glosario](#13-glosario)
14. [Estado y limitaciones](#14-estado-y-limitaciones)

---

## 1. ¿Qué es este proyecto?

Es el backend de un POS. La idea es simple: una tienda abre la caja, vende productos,
cobra con uno o varios métodos de pago, descuenta stock y al final del día cierra la caja
comparando el efectivo contado contra el esperado.

### Módulos implementados

| Módulo | Qué resuelve |
|---|---|
| Catálogo | CRUD de categorías, marcas, proveedores y productos |
| Inventario | Kardex de entradas, salidas y ajustes, con stock transaccional |
| Clientes | CRUD de clientes con documento único |
| Seguridad | Usuarios, roles, login JWT y autorización por rol |
| Caja | Apertura y cierre de turnos, arqueo de efectivo |
| Ventas | Ticket con detalle, pagos mixtos, impuestos, descuentos, cambio de efectivo y anulación auditada |
| Reportes | Resumen de ventas, medios de pago, más vendidos, stock bajo, cierre y ventas por día |

### Lo que este MVP **no** hace (todavía)

- No procesa devoluciones de mercancía ni notas de crédito. La anulación solo cambia el estado, repone stock y deja auditoría; el reintegro del pago se gestiona fuera del sistema. **Sí** calcula y registra el cambio (vuelto) de los pagos en efectivo.
- No tiene CRUD de métodos de pago (vienen precargados).
- No exporta reportes a CSV/PDF.
- No maneja múltiples sucursales ni múltiples cajas físicas.
- El campo `pin` de usuarios existe en la base pero no se usa en la API.

Estas limitaciones están detalladas en [Estado y limitaciones](#14-estado-y-limitaciones).

---

## 2. Inicio rápido en 5 minutos

### Requisitos

- **JDK 25** (`java -version` debe mostrar 25).
- **Docker** y **Docker Compose**.
- No necesitas Maven instalado: el proyecto incluye `./mvnw`.

### Paso 1 — Levantar PostgreSQL

```bash
docker compose up -d
```

Esto crea el contenedor `pos-postgres` con:

| Dato | Valor |
|---|---|
| Base de datos | `pos_db` |
| Usuario | `postgres` |
| Contraseña | `postgres` |
| Puerto local | `5433` (mapea al 5432 del contenedor) |

Verifica que esté arriba:

```bash
docker ps --filter name=pos-postgres
```

### Paso 2 — Arrancar la aplicación

```bash
./mvnw spring-boot:run
```

En el primer arranque, Liquibase crea todas las tablas y se crean:

- Roles `Administrador` y `Cajero`.
- Usuario administrador `admin@pos.local` / `admin123`.
- Métodos de pago `Efectivo`, `Tarjeta` y `Transferencia`.

Para ver el SQL de Hibernate mientras desarrollas:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Paso 3 — Comprobar que está vivo

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

### Paso 4 — Login y primer request

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@pos.local","password":"admin123"}' \
  | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")

curl http://localhost:8080/api/productos \
  -H "Authorization: Bearer $TOKEN"
```

Si no tienes `python3`, instala `jq` y usa `| jq -r .token`.

### Paso 5 — Abrir la documentación interactiva

Abre en el navegador:

```
http://localhost:8080/scalar
```

Scalar lee el OpenAPI de `/v3/api-docs` y permite probar endpoints con el token.

> **Importante:** si cambias dependencias (por ejemplo, agregas una librería), debes
> **detener y volver a arrancar** la aplicación. Recargar clases en caliente no actualiza
> el classpath de la JVM.

---

## 3. Arquitectura explicada

### Vista general

El backend sigue una arquitectura de **puertos y adaptadores** (hexagonal simplificada):

```mermaid
flowchart LR
  Client["Web-Pos / curl"] -->|HTTP JSON + JWT| Web["web<br/>Controllers · DTOs · Mappers"]
  Web --> App["application<br/>Casos de uso"]
  App --> Domain["domain<br/>Modelos · Reglas · Puertos"]
  App -.-> Ports["domain/port<br/>Interfaces"]
  Ports -.implementa.-> Infra["infrastructure<br/>JPA · Seguridad · Config"]
  Infra --> DB[("PostgreSQL")]
```

- **web** recibe HTTP, valida DTOs y traduce a comandos.
- **application** orquesta los casos de uso y las transacciones.
- **domain** contiene las reglas y no depende de Spring ni JPA.
- **infrastructure** implementa los puertos con JPA, BCrypt, JWT y configuración.

### Capas

```
Cliente HTTP
    │
    ▼
web            Controllers, DTOs, mappers de entrada/salida, manejo de errores
    │
    ▼
application    Casos de uso: orquestan reglas y transacciones
    │
    ▼
domain         Modelos, reglas de negocio, puertos (interfaces) y excepciones
    ▲
    │
infrastructure Adaptadores: JPA, repositorios Spring Data, mappers, seguridad, configuración
    │
    ▼
PostgreSQL
```

La regla de oro es que **el dominio no conoce Spring ni JPA**. Los casos de uso dependen
de interfaces (puertos) y la infraestructura las implementa.

### Principios de diseño

| Principio | Cómo se aplica |
|---|---|
| Dominio aislado | `domain` no importa Spring, JPA ni HTTP |
| Inversión de dependencias | Los casos de uso dependen de interfaces, no de repositorios concretos |
| Transacciones en aplicación | `@Transactional` en los casos de uso; rollback ante cualquier error |
| Servidor como autoridad | Precios, impuestos, descuentos, totales y stock se calculan en el backend |
| Borrado lógico | Catálogos y clientes usan `esta_activo`; no se borran filas |
| Esquema versionado | Liquibase es el único dueño del esquema |
| Seguridad stateless | JWT firmado; el servidor no guarda sesión |

### Mapa de módulos

| Módulo | Modelo / reglas | Caso de uso | Puerto | Controller |
|---|---|---|---|---|
| Catálogo | `Producto`, `Categoria`, `Marca`, `Proveedor` | Crear, actualizar, eliminar, consultar | `IProductoDomainRepositoryPort`, `ICategoriaRepositoryPort`, … | `ProductoController`, `CategoriaController`, … |
| Inventario | `MovimientoStock` | Registrar y consultar Kardex | `IMovimientoStockRepositoryPort` | `MovimientoStockController` |
| Clientes | `Cliente` | CRUD | `IClienteRepositoryPort` | `ClienteController` |
| Seguridad | `Usuario`, `Rol` | Login, CRUD, hashing | `IUsuarioRepositoryPort`, `IRolRepositoryPort`, `IPasswordHasherPort` | `AuthController`, `UsuarioController`, `RolController` |
| Caja | `TurnoCaja` | Abrir, cerrar y consultar turnos | `ITurnoCajaRepositoryPort` | `TurnoCajaController` |
| Ventas | `Venta`, `DetalleVenta`, `Pago` | Crear, consultar, anular y calcular cambio | `IVentaRepositoryPort`, `IPagoRepositoryPort` | `VentaController` |
| Reportes | `ResumenVentas`, `CierreTurno`, … | Consultas agregadas | `IReporteRepositoryPort` | `ReporteController` |

### ¿Dónde está cada cosa?

| Paquete | Qué encontrarás |
|---|---|
| `domain/model` | Clases como `Producto`, `Venta`, `TurnoCaja`, `Cliente` y sus reglas |
| `domain/port` | Interfaces `IProductoDomainRepositoryPort`, `IVentaRepositoryPort`, etc. |
| `domain/exception` | Excepciones de negocio (`ProductoNoEncontradoException`, etc.) |
| `application/usecase` | Un caso de uso por acción: `CrearVentaUseCase`, `AbrirTurnoCajaUseCase` |
| `application/command` | Objetos de entrada de casos de uso complejos (`CrearVentaCommand`) |
| `infrastructure/persistence` | Entidades JPA, repositorios Spring Data, mappers y adaptadores |
| `infrastructure/security` | Configuración de Spring Security, JWT, BCrypt y datos iniciales |
| `infrastructure/config` | Configuración de OpenAPI/Scalar |
| `web/controller` | Endpoints REST |
| `web/dto` | Records de entrada y salida de la API |
| `web/mapper` | Conversión DTO ↔ dominio |
| `web/exception` | Traducción de excepciones a respuestas JSON |

### Ejemplo: qué ocurre en `POST /api/ventas`

1. **`VentaController`** recibe el JSON y lo valida con Jakarta Validation.
2. **`VentaRequestMapper`** convierte el DTO en un `CrearVentaCommand`.
3. **`CrearVentaUseCase`** abre una transacción y:
   - Busca el usuario autenticado y el turno abierto.
   - Bloquea los productos con lock pesimista.
   - Calcula descuentos, impuestos y total en el servidor.
   - Valida que los pagos sumen exactamente el total.
   - Calcula el cambio de los pagos en efectivo.
   - Descuenta stock.
   - Guarda la venta, sus detalles y pagos.
   - Registra una salida en el Kardex por cada producto.
4. **`VentaRepositoryAdapter`** persiste mediante JPA.
5. **`VentaResponseMapper`** arma la respuesta JSON.
6. Si algo falla, la transacción hace **rollback** y no se guarda nada.

### Mapa de clases y dependencias

Todas las funcionalidades siguen el mismo camino. Si respetas esta dirección, el dominio
sigue aislado y los cambios quedan localizados:

```mermaid
flowchart LR
  HTTP["HTTP JSON"] --> C["Controller"]
  C --> RQ["Request DTO"]
  C --> RM["Request Mapper"]
  RM --> CMD["Command (opcional)"]
  C --> UC["Use Case"]
  CMD --> UC
  UC --> DOM["Modelo de dominio"]
  UC --> PORT["Puerto (interfaz)"]
  PORT -. implementa .-> ADP["Adapter JPA"]
  ADP --> ENT["Entity JPA"]
  ENT --> DB[("PostgreSQL")]
  UC --> RESP["Response Mapper"]
  RESP --> RD["Response DTO"]
  RD --> HTTP
```

Reglas de dependencia:

- `web` puede depender de `application` y `domain`, nunca de `infrastructure`.
- `application` depende de `domain` (modelos y puertos), no de JPA.
- `infrastructure` implementa los puertos y es la única capa que conoce Hibernate/JPA.
- `domain` no importa Spring, JPA, HTTP ni DTOs.

#### Clases por módulo

| Módulo | Controller | DTO de entrada | Comando | Caso de uso | Puerto | Adaptador | Entidad | DTO de salida |
|---|---|---|---|---|---|---|---|---|
| Catálogo | `ProductoController`, `CategoriaController`, `MarcaController`, `ProveedorController` | `ProductoCreateRequest` / `UpdateRequest`, etc. | No aplica | `CrearProductoUseCase`, `ActualizarProductoUseCase`, `EliminarProductoUseCase`, `ConsultarProductosUseCase`, etc. | `IProductoDomainRepositoryPort`, `ICategoriaRepositoryPort`, `IMarcaRepositoryPort`, `IProveedorRepositoryPort` | `ProductoRepositoryAdapter`, `CategoriaRepositoryAdapter`, `MarcaRepositoryAdapter`, `ProveedorRepositoryAdapter` | `ProductoEntity`, `CategoriaEntity`, `MarcaEntity`, `ProveedorEntity` | `ProductoResponse`, `CategoriaResponse`, `MarcaResponse`, `ProveedorResponse` |
| Inventario | `MovimientoStockController` | `MovimientoStockCreateRequest` | No aplica | `RegistrarMovimientoStockUseCase`, `ConsultarMovimientosStockUseCase` | `IMovimientoStockRepositoryPort` | `MovimientoStockRepositoryAdapter` | `MovimientoStockEntity` | `MovimientoStockResponse` |
| Clientes | `ClienteController` | `ClienteCreateRequest` / `UpdateRequest` | No aplica | `CrearClienteUseCase`, `ActualizarClienteUseCase`, `EliminarClienteUseCase`, `ConsultarClientesUseCase` | `IClienteRepositoryPort` | `ClienteRepositoryAdapter` | `ClienteEntity` | `ClienteResponse` |
| Seguridad | `AuthController`, `UsuarioController`, `RolController` | `LoginRequest`, `UsuarioCreateRequest`, `RolCreateRequest`, etc. | No aplica | `CrearUsuarioUseCase`, `ActualizarUsuarioUseCase`, `EliminarUsuarioUseCase`, `ConsultarUsuariosUseCase`, `CrearRolUseCase`, etc. | `IUsuarioRepositoryPort`, `IRolRepositoryPort`, `IPasswordHasherPort` | `UsuarioRepositoryAdapter`, `RolRepositoryAdapter`, `BCryptPasswordHasher` | `UsuarioEntity`, `RolEntity` | `LoginResponse`, `UsuarioResponse`, `RolResponse` |
| Caja | `TurnoCajaController` | `TurnoCajaAbrirRequest`, `TurnoCajaCerrarRequest` | No aplica | `AbrirTurnoCajaUseCase`, `CerrarTurnoCajaUseCase`, `ConsultarTurnosCajaUseCase` | `ITurnoCajaRepositoryPort` | `TurnoCajaRepositoryAdapter` | `TurnoCajaEntity` | `TurnoCajaResponse` |
| Ventas | `VentaController` | `VentaCreateRequest`, `AnularVentaRequest` | `CrearVentaCommand` | `CrearVentaUseCase`, `ConsultarVentasUseCase`, `AnularVentaUseCase` | `IVentaRepositoryPort`, `IPagoRepositoryPort`, `IMetodoPagoRepositoryPort` | `VentaRepositoryAdapter`, `PagoRepositoryAdapter`, `MetodoPagoRepositoryAdapter` | `VentaEntity`, `DetalleVentaEntity`, `PagoEntity`, `MetodoPagoEntity` | `VentaResponse`, `VentaResumenResponse`, `PagoResponse`, `DetalleVentaResponse` |
| Reportes | `ReporteController` | — | No aplica | `ConsultarReportesUseCase` | `IReporteRepositoryPort` | `ReporteRepositoryAdapter` | Consultas JPQL sobre entidades | `ResumenVentasResponse`, `ResumenVentasPorMetodoPagoResponse`, `ProductoMasVendidoResponse`, `ProductoStockBajoResponse`, `CierreTurnoResponse`, `VentaPorDiaResponse` |

> Los mappers de salida (`VentaResponseMapper`, `ProductoResponseMapper`, etc.) viven en
> `web/mapper`; los mappers de persistencia (`VentaMapper`, `ProductoMapper`, etc.) viven en
> `infrastructure/persistence/mappers`. No los mezcles: uno traduce DTO ↔ dominio y el otro
> dominio ↔ entidad JPA.

#### Cadena exacta de una venta

```text
POST /api/ventas
  VentaController.create(VentaCreateRequest, Authentication)
    VentaRequestMapper.toCommand(...)                  → CrearVentaCommand
      CrearVentaUseCase.ejecutar(command, email)        @Transactional
        IUsuarioRepositoryPort.findByEmail(...)         → Usuario
        ITurnoCajaRepositoryPort.findAbierto()          → TurnoCaja
        IClienteRepositoryPort.findById(...)            → Cliente (opcional)
        IProductoDomainRepositoryPort
            .findByProductoIdParaActualizar(...)        → Producto con lock
        new DetalleVenta() + new Pago()                 → modelo de dominio
        Pago.registrarPagoEfectivo(...)                 → calcula cambio
        Venta.validarPagos()                            → suma == total
        IVentaRepositoryPort.save(venta)                → VentaRepositoryAdapter
            VentaMapper.toEntity(...)                   → VentaEntity + PagoEntity
        IMovimientoStockRepositoryPort.save(...)        → Kardex SALIDA
    VentaResponseMapper.toResponse(venta)               → VentaResponse
```

### Flujos clave paso a paso

#### 1. Login y autorización

1. `AuthController` recibe `LoginRequest`.
2. Spring Security delega en `UsuarioDetailsService` + `BCryptPasswordEncoder`.
3. `JwtService` firma un token HS256 con `sub` (email) y `roles`.
4. `SecurityConfig` valida el token en cada request y aplica las reglas por ruta.
5. Los controllers obtienen el email con `Authentication.getName()`; **nunca** confían en un
   usuario enviado en el body.

#### 2. Registrar una venta

1. `VentaController` valida el DTO con Jakarta Validation.
2. `VentaRequestMapper` arma `CrearVentaCommand` (items + pagos).
3. `CrearVentaUseCase` abre una transacción y valida usuario, turno abierto y cliente.
4. Bloquea cada producto con lock pesimista y rechaza productos repetidos o inactivos.
5. Calcula base, descuento, impuesto y total **en el servidor**.
6. Procesa los pagos:
   - busca y valida cada `MetodoPago`;
   - efectivo → `Pago.registrarPagoEfectivo(montoRecibido)`;
   - tarjeta/transferencia → `Pago.registrarPagoSinCambio(referencia)`;
   - valida que `Σ monto` sea exactamente el total.
7. Descuenta stock, guarda la venta con detalles y pagos.
8. Registra un `MovimientoStock` de tipo `SALIDA` por producto.
9. Si cualquier paso falla, rollback completo.
10. `VentaResponseMapper` devuelve la venta con `montoRecibido` y `cambioEntregado`.

#### 3. Cobro en efectivo y cálculo del cambio

El cliente **nunca** envía `cambioEntregado`; solo puede enviar `montoRecibido`.

```text
montoRecibido  = efectivo entregado por el cliente (opcional)
monto          = importe aplicado a la venta (obligatorio)
cambioEntregado = montoRecibido - monto
```

Reglas exactas:

| Caso | Comportamiento |
|---|---|
| Efectivo sin `montoRecibido` | Se asume pago exacto: `montoRecibido = monto`, cambio `0.00` |
| Efectivo con `montoRecibido = monto` | Cambio `0.00` |
| Efectivo con `montoRecibido > monto` | Cambio = diferencia |
| Efectivo con `montoRecibido < monto` | `400`: “El monto recibido no puede ser menor al monto del pago.” |
| Tarjeta/transferencia sin `montoRecibido` | Cambio `0.00`, `montoRecibido = null` |
| Tarjeta/transferencia con `montoRecibido = monto` | Se acepta, pero se guarda `montoRecibido = null` y cambio `0.00` |
| Tarjeta/transferencia con `montoRecibido ≠ monto` | `400`: “Solo el efectivo puede generar cambio.” |

> La suma de pagos se valida con `monto`, **no** con `montoRecibido`. El cambio no altera el
> total de la venta ni el efectivo esperado del turno: el cierre de caja sigue sumando
> `pagos.monto` de los pagos en efectivo.

#### 4. Anular una venta

1. `VentaController` recibe `AnularVentaRequest` y el usuario autenticado.
2. `AnularVentaUseCase` valida rol `Administrador`, venta `Completada` y turno abierto.
3. Marca la venta como `Anulada` con fecha, usuario y motivo.
4. Repone stock producto por producto y registra `ENTRADA` en el Kardex.
5. Conserva detalles y pagos originales; reportes y cierre excluyen la venta anulada.

#### 5. Abrir y cerrar caja

1. `AbrirTurnoCajaUseCase` valida que no exista otro turno abierto y crea el turno con el
   usuario del token.
2. `CerrarTurnoCajaUseCase` valida autoría o rol `Administrador`.
3. Calcula `montoFinalSistema = montoInicial + Σ pagos.monto en efectivo` de ventas
   `Completada`.
4. Guarda `montoFinalReal`, `diferencia` y estado `Cerrado`.

#### 6. Movimiento de stock

1. `MovimientoStockController` recibe `MovimientoStockCreateRequest`.
2. `RegistrarMovimientoStockUseCase` bloquea el producto.
3. `ENTRADA` suma, `SALIDA` resta validando stock y `AJUSTE` fija el valor.
4. Guarda el movimiento inmutable en el Kardex.

### Guía rápida: ¿dónde modifico si quiero cambiar…?

| Quiero cambiar… | Archivos que debo tocar |
|---|---|
| Una regla de negocio (pagos, stock, caja) | `domain/model/*` y/o `application/usecase/*` |
| El cálculo del cambio de efectivo | `domain/model/Pago.java` + `CrearVentaUseCase` |
| El contrato JSON de una venta | `web/dto/VentaCreateRequest.java`, `web/dto/PagoResponse.java`, `web/mapper/VentaRequestMapper.java`, `web/mapper/VentaResponseMapper.java` |
| La persistencia de un campo | `infrastructure/persistence/entity/*Entity.java` + `infrastructure/persistence/mappers/*Mapper.java` |
| El esquema de la base | nuevo changeset en `db/changelog/` + `db.changelog-master.yaml` |
| Un endpoint existente | `web/controller/*Controller.java` + su caso de uso |
| Un nuevo endpoint | modelo → puerto → adaptador → caso de uso → DTO → mapper → controller → prueba |
| Permisos de una ruta | `infrastructure/security/SecurityConfig.java` |
| Un reporte | `domain/port/IReporteRepositoryPort.java` + `ReporteRepositoryAdapter` + `ConsultarReportesUseCase` + `ReporteResponseMapper` |
| Seguridad, JWT o bootstrap | `infrastructure/security/*` |
| Documentación OpenAPI/Scalar | `infrastructure/config/OpenApiConfig.java` |

### Transacciones y concurrencia

- **Crear venta:** una única transacción bloquea los productos con lock pesimista, valida
  stock y pagos, guarda venta/detalle/pagos y registra el Kardex. Si algo falla, rollback.
- **Anular venta:** bloquea la venta, valida que el turno siga abierto, repone stock y registra
  una `ENTRADA` en el Kardex. También es atómico.
- **Movimientos de stock:** bloquean la fila del producto para evitar carreras entre entradas,
  salidas y ventas concurrentes.
- **Turno único:** un índice único parcial en `turnos_caja` impide más de un turno abierto.
- **Reportes:** consultas de solo lectura (`@Transactional(readOnly = true)`).
- **Base de datos:** los `CHECK`, `UNIQUE` y `FOREIGN KEY` son la segunda línea de defensa.

### Seguridad en la arquitectura

- `SecurityConfig` define la cadena de filtros, CORS, rutas públicas y roles.
- `UsuarioDetailsService` carga el usuario y `BCryptPasswordEncoder` valida la contraseña.
- El login emite un JWT HS256; las peticiones lo validan como resource server.
- Rutas de administración: `/api/roles/**`, `/api/usuarios/**`, `/api/reportes/**` y
  `POST /api/ventas/*/anular`.
- La autorización vive en la capa de seguridad, no en los controllers.
- JWT es stateless: un token ya emitido conserva sus roles hasta expirar.

### Arquitectura de despliegue

```mermaid
flowchart LR
  Browser["Navegador / Web-Pos"] -->|HTTP/HTTPS| Web["Nginx<br/>SPA + proxy /api"]
  Web -->|/api| API["Spring Boot<br/>API REST"]
  API -->|JDBC| DB[("PostgreSQL")]
```

En producción, el frontend se sirve con Nginx y este hace de proxy de `/api` hacia la API.
La API y PostgreSQL quedan en la red interna de Docker, sin exponerse a Internet.
El compose de producción y la guía de despliegue están en el README de **Web-Pos**
(sección “Despliegue con Docker para el frontend”); este repositorio aporta el `Dockerfile` de
la API.

### Cómo agregar un endpoint (receta)

1. Crea o modifica el **modelo de dominio** si hay una regla nueva.
2. Agrega el método al **puerto** (`domain/port`).
3. Implementa el método en el **adaptador** (`infrastructure/persistence/adapters`).
4. Crea el **caso de uso** en `application/usecase`.
5. Crea los **DTOs** de entrada/salida en `web/dto` y sus **mappers**.
6. Agrega el endpoint en el **controller**.
7. Escribe una **prueba unitaria** del caso de uso.
8. Si cambia el esquema, crea un **nuevo changeset** de Liquibase (nunca edites uno ya aplicado).
9. Actualiza este README y, si aplica, `docs/modelo-de-datos.md`.

---

## 4. Configuración

La configuración principal está en `src/main/resources/application.yaml`.

### Variables de entorno

Hay una plantilla en `.env.example`. Spring Boot no lee `.env` automáticamente: expórtalo
desde tu shell, IDE o Docker.

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/pos_db` | URL JDBC |
| `DB_USERNAME` | `postgres` | Usuario de base de datos |
| `DB_PASSWORD` | `postgres` | Contraseña |
| `JWT_SECRET` | Clave de desarrollo de 32+ bytes | Firma de los tokens; cámbiala en producción |
| `JWT_EXPIRATION_MINUTES` | `480` | Vigencia del token (8 horas) |
| `ADMIN_NOMBRE` | `Administrador` | Nombre del admin inicial |
| `ADMIN_EMAIL` | `admin@pos.local` | Email del admin inicial |
| `ADMIN_PASSWORD` | `admin123` | Contraseña del admin inicial |

### Perfiles

| Perfil | Qué cambia |
|---|---|
| `default` | Logs `INFO`, sin SQL, pensado para uso normal |
| `dev` | SQL de Hibernate y logs `DEBUG` de `com.pos.api` |

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Otros ajustes

- `spring.jpa.hibernate.ddl-auto=validate`: Hibernate **valida** el esquema, no lo crea.
- `spring.jpa.open-in-view=false`: evita consultas perezosas fuera de la transacción.
- `server.port=8080` (se puede sobreescribir con `SERVER_PORT`).
- `scalar.enabled=true`, `scalar.path=/scalar`, `scalar.url=/v3/api-docs`.
- `management.endpoints.web.exposure.include=health`: solo se expone el health check.

### Despliegue con Docker para API y PostgreSQL

Esta sección despliega **solo la API y su base de datos**. La API queda publicada en el puerto
**8086**; PostgreSQL queda en la red interna de Docker, sin puerto público. El frontend se
despliega por separado en el proyecto **Web-Pos** (puerto **8087**) y consume esta API.

```text
Internet / Web-Pos :8087
        │
        ▼
   API :8086 ──▶ PostgreSQL (red interna)
```

Archivos:

| Archivo | Uso |
|---|---|
| `Dockerfile` | Build multi-stage y runtime JRE 25 |
| `docker-compose.prod.yml` | API + PostgreSQL |
| `deploy/env.example` | Variables de producción |
| `.dockerignore` | Excluye `target`, `.git`, `.idea`, etc. |

#### 1. Requisitos

- Ubuntu 26.04 LTS o compatible.
- Docker Engine y Docker Compose plugin.
- 2 GB de RAM y 10 GB de disco recomendados.
- Puerto **8086** disponible.

Instalación de Docker:

```bash
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg

sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg \
  -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] \
https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
  | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io \
  docker-buildx-plugin docker-compose-plugin

sudo usermod -aG docker "$USER"
```

Cerrá y volvé a abrir la sesión SSH. Verificá:

```bash
docker --version
docker compose version
```

#### 2. Copiar el proyecto

```bash
sudo mkdir -p /opt/pos
sudo chown "$USER:$USER" /opt/pos
cd /opt/pos
git clone <url-del-repo-api> ApiPOs
cd ApiPOs
```

#### 3. Configurar variables

```bash
cp deploy/env.example deploy/.env
nano deploy/.env
```

```dotenv
POSTGRES_PASSWORD=una-password-larga
JWT_SECRET=una-clave-de-al-menos-32-bytes
JWT_EXPIRATION_MINUTES=480
ADMIN_NOMBRE=Administrador
ADMIN_EMAIL=admin@tudominio.com
ADMIN_PASSWORD=una-password-de-admin-larga
API_PORT=8086
```

Generá secretos:

```bash
openssl rand -base64 48
```

> `deploy/.env` está ignorado por Git. No lo subas.
> El admin se crea en el primer arranque. Cambiar `ADMIN_PASSWORD` después no actualiza un
> usuario existente.

#### 4. Construir y levantar

```bash
cd /opt/pos/ApiPOs
docker compose -f docker-compose.prod.yml --env-file deploy/.env up -d --build
```

Verificá:

```bash
docker compose -f docker-compose.prod.yml --env-file deploy/.env ps
curl http://localhost:8086/actuator/health
```

Esperado: `{"status":"UP"}` y contenedores `healthy`.

Login:

```bash
curl -X POST http://localhost:8086/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@tudominio.com","password":"TU_PASSWORD_ADMIN"}'
```

La API expone Swagger/Scalar en:

```text
http://TU_IP:8086/scalar
```

#### 5. Datos de ejemplo (opcional)

```bash
cd /opt/pos/ApiPOs
docker compose -f docker-compose.prod.yml --env-file deploy/.env \
  exec -T postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  < scripts/seed-datos-prueba.sql
```

#### 6. Logs y operación

```bash
cd /opt/pos/ApiPOs
COMPOSE="docker compose -f docker-compose.prod.yml --env-file deploy/.env"

$COMPOSE logs -f api postgres
$COMPOSE restart api
$COMPOSE down          # detener sin borrar datos
$COMPOSE down -v       # borrar también la base (destructivo)
```

#### 7. Actualizar

```bash
cd /opt/pos/ApiPOs
git pull
docker compose -f docker-compose.prod.yml --env-file deploy/.env up -d --build
```

Liquibase aplica las migraciones nuevas al reiniciar la API.

#### 8. Backup y restauración

```bash
mkdir -p /opt/pos/backups
cd /opt/pos/ApiPOs
docker compose -f docker-compose.prod.yml --env-file deploy/.env \
  exec -T postgres pg_dump -U postgres pos_db \
  | gzip > /opt/pos/backups/pos-api-$(date +%F-%H%M).sql.gz
```

```bash
gunzip -c /opt/pos/backups/pos-api-2026-12-02-1200.sql.gz \
  | docker compose -f docker-compose.prod.yml --env-file deploy/.env \
    exec -T postgres psql -U postgres -d pos_db
```

#### 9. Seguridad y red

- La base de datos **no** se publica en el host.
- La API se publica en `8086` para que el frontend la consuma.
- Si el frontend está en otro servidor, permití `8086` solo desde la IP privada del frontend.
- No expongas `8086` abiertamente a Internet; el frontend debe ir por HTTPS y la API por red
  privada.
- Cambiá todas las contraseñas por defecto y mantené Docker actualizado.

#### 10. Problemas comunes

| Síntoma | Causa | Solución |
|---|---|---|
| `api` reiniciando | DB no lista o password mal | `logs api` y `POSTGRES_PASSWORD` |
| `JWT_SECRET` inválido | Menos de 32 bytes | Generar con `openssl rand -base64 48` |
| `port 8086 already in use` | Otro proceso usa el puerto | Cambiar `API_PORT` o liberar el puerto |
| `Liquibase checksum` | Changeset editado | Crear un changeset nuevo |
| El frontend no conecta | API no accesible desde el contenedor web | Revisar `API_UPSTREAM` y firewall |
| El admin no cambia de password | El usuario ya existía | Actualizarlo por API/DB |

> El `docker-compose.yaml` de la raíz es solo para desarrollo local de PostgreSQL en `5433`.
> Para producción se usa `docker-compose.prod.yml`.

---

## 5. Modelo de datos

El esquema tiene **13 tablas de negocio** agrupadas en 5 módulos. El diccionario completo, con todas
las columnas, tipos, índices y restricciones, está en
[`docs/modelo-de-datos.md`](docs/modelo-de-datos.md).

### Diagrama de relaciones

```mermaid
erDiagram
    CATEGORIAS      ||--o{ PRODUCTOS          : clasifica
    MARCAS          ||--o{ PRODUCTOS          : fabrica
    PROVEEDORES     ||--o{ PRODUCTOS          : suministra
    PRODUCTOS       ||--o{ MOVIMIENTOS_STOCK  : registra
    USUARIOS        ||--o{ MOVIMIENTOS_STOCK  : autor
    VENTAS          ||--o{ MOVIMIENTOS_STOCK  : genera
    ROLES           ||--o{ USUARIOS           : asigna
    USUARIOS        ||--o{ TURNOS_CAJA        : abre
    USUARIOS        ||--o{ VENTAS             : cobra
    CLIENTES        ||--o{ VENTAS             : compra
    TURNOS_CAJA     ||--o{ VENTAS             : agrupa
    VENTAS          ||--o{ DETALLE_VENTAS     : contiene
    VENTAS          ||--o{ PAGOS              : tiene
    METODOS_PAGO    ||--o{ PAGOS              : clasifica
```

### Convenciones importantes

- **Claves primarias UUID** con nombre `<entidad>_id`. Las genera la aplicación
  (`GenerationType.UUID`), no la base de datos.
- **Auditoría**: todas las tablas tienen `fecha_alta` y `ultima_actualizacion`.
- **Borrado lógico**: catálogos y clientes usan `esta_activo`; nunca se borran filas.
- **Historial**: ventas, detalles, pagos y movimientos de stock **no** se borran.
- **Dinero**: `NUMERIC(10,2)` / `DECIMAL(10,2)`. Nunca uses `float` para dinero.
- **Fechas**: `timestamp without time zone`; la aplicación usa `LocalDateTime`.
- **Zona horaria**: el servidor y la base deben compartir zona horaria.

### Reglas de negocio clave

| Regla | Dónde vive |
|---|---|
| `ENTRADA` suma stock, `SALIDA` resta y exige stock suficiente, `AJUSTE` fija el stock | `MovimientoStock` / `RegistrarMovimientoStockUseCase` |
| Los pagos deben sumar exactamente el total de la venta | `CrearVentaUseCase` |
| En efectivo, `cambioEntregado = montoRecibido − monto`; si falta `montoRecibido` se asume pago exacto | `Pago.registrarPagoEfectivo` + `CrearVentaUseCase` |
| Tarjeta y transferencia no generan cambio | `Pago.registrarPagoSinCambio` + `CrearVentaUseCase` |
| El total se calcula en el servidor, nunca se confía en el precio del cliente | `CrearVentaUseCase` |
| Solo puede existir un turno de caja abierto | Índice único parcial + `AbrirTurnoCajaUseCase` |
| Solo el autor del turno o un `Administrador` pueden cerrarlo | `CerrarTurnoCajaUseCase` |
| El documento de cliente es único y se normaliza a mayúsculas | `CrearClienteUseCase` |
| El SKU y el código de barras son únicos | `Producto` + validaciones de caso de uso |
| Un producto inactivo no se puede vender | `CrearVentaUseCase` |

### Cálculo de una venta

Para cada línea:

```
base       = precio_venta × cantidad
descuento  = base × (descuento_porcentaje / 100)
subtotal   = base − descuento
impuesto   = subtotal × (tasa_impuesto / 100)
total      = Σ subtotal + Σ impuesto
```

`ventas.subtotal` guarda la suma de las bases (antes de descuento), `total_descuentos` la
suma de descuentos, `total_impuestos` la suma de impuestos y `total` el monto final.
Cada `detalle_ventas.subtotal` guarda el neto de descuento **sin** impuesto.

### Cálculo de los pagos y del cambio

```
monto          = importe aplicado a la venta
Σ monto        = ventas.total          (validación obligatoria)
montoRecibido  = efectivo entregado     (solo efectivo; opcional)
cambioEntregado = montoRecibido − monto (solo efectivo; nunca negativo)
```

- `pagos.monto` es lo que cuenta para el total y para el cierre de caja.
- `pagos.monto_recibido` es informativo: cuánto entregó el cliente.
- `pagos.cambio_entregado` lo calcula el backend; el cliente no lo envía.
- Los pagos que no son efectivo guardan `monto_recibido = NULL` y `cambio_entregado = 0`.

### Migraciones de Liquibase

El esquema se versiona **solo** con Liquibase. Los changesets están en
`src/main/resources/db/changelog/` y se incluyen en `db.changelog-master.yaml`.

| Changeset | Qué hace |
|---|---|
| `001-create-initial-schema.yaml` | Crea `categorias`, `marcas`, `proveedores`, `productos` y sus FKs |
| `002-align-schema.yaml` | Defaults de `esta_activo`, stock y `mostrar_en_pos`; unique de documento fiscal; índices de productos |
| `003-create-movimientos-stock.yaml` | Crea `movimientos_stock`, FK a productos e índices |
| `004-create-roles-usuarios.yaml` | Crea `roles`, `usuarios`, FK de rol y FK de `movimientos_stock.usuario_id` |
| `005-create-clientes.yaml` | Crea `clientes` e índice por nombre |
| `006-create-turnos-caja.yaml` | Crea `turnos_caja`, FKs, checks, índices y unique parcial de turno abierto |
| `007-create-ventas.yaml` | Secuencia de tickets, `metodos_pago`, `ventas`, `detalle_ventas`, `pagos`, FKs, índices, checks y métodos de pago iniciales |
| `008-anulacion-ventas.yaml` | Columnas de auditoría de anulación en `ventas`, FK a usuarios, índice y check |
| `009-cambio-efectivo.yaml` | Agrega `pagos.monto_recibido` y `pagos.cambio_entregado` con el check `ck_pagos_cambio` |

Reglas para migrar:

1. Nunca edites un changeset ya aplicado: Liquibase guarda checksums y fallará al arrancar.
2. Crea un archivo nuevo `010-descripcion-corta.yaml` con un `id` único.
3. Agrégalo al final de `db.changelog-master.yaml`.
4. Arranca la API para que se aplique (o reinicia el contenedor).
5. Actualiza la entidad JPA, el mapper de persistencia y, si aplica, los DTOs.
6. Actualiza `docs/modelo-de-datos.md` y este README.
7. Si necesitas revertir, crea otro changeset que deshaga el cambio; no borres el original.

El detalle columna por columna está en [`docs/modelo-de-datos.md`](docs/modelo-de-datos.md).

---

## 6. Seguridad y roles

### Cómo funciona el login

1. El cliente envía `POST /api/auth/login` con email y contraseña.
2. Spring Security valida la contraseña contra el hash BCrypt de `usuarios.password_hash`.
3. Si es correcta, `JwtService` emite un token firmado HS256 con:
   - `sub` = email
   - `roles` = nombres de rol
   - `iat` / `exp`
4. El cliente envía el token en cada request:

   ```http
   Authorization: Bearer <token>
   ```

5. Un filtro de Spring Security valida firma y expiración y carga los roles.
6. Si el token falta o es inválido → `401`. Si el rol no alcanza → `403`.

### Roles

| Rol | Permisos |
|---|---|
| `Administrador` | Todo: catálogos, inventario, clientes, caja, ventas, usuarios, roles y reportes |
| `Cajero` | Todo el resto de la API: catálogos, inventario, clientes, caja, ventas y consultas. **No** puede administrar usuarios, roles, ver reportes ni anular ventas |

Rutas restringidas a `Administrador`:

```
/api/roles/**
/api/usuarios/**
/api/reportes/**
```

### Usuario administrador inicial

Se crea solo si el email no existe, usando `ADMIN_EMAIL` y `ADMIN_PASSWORD`. Cámbialos en
producción. Si el usuario ya existe, la aplicación **no** actualiza su contraseña.

### Detalle importante: JWT es stateless

Un token ya emitido conserva los roles con los que se creó hasta que expira. Si desactivas
un usuario o le cambias el rol, el token anterior seguirá funcionando hasta su vencimiento.
Para producción, considera tokens de corta duración o una lista de revocación.

---

## 7. Flujo completo de una venta

Este es el camino feliz de una venta, pensado para probar el MVP de punta a punta.

### Paso 1 — Login como administrador

```bash
ADMIN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@pos.local","password":"admin123"}' \
  | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")
```

### Paso 2 — Crear un cajero (opcional)

Primero necesitas el `rolId` de `Cajero`:

```bash
curl http://localhost:8080/api/roles -H "Authorization: Bearer $ADMIN"
```

Luego crea el usuario:

```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Cajero Demo",
    "email": "cajero@pos.local",
    "password": "cajero123",
    "rolId": "<ROL_ID_CAJERO>"
  }'
```

Inicia sesión como cajero:

```bash
CAJERO=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"cajero@pos.local","password":"cajero123"}' \
  | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")
```

### Paso 3 — Abrir el turno de caja

```bash
curl -X POST http://localhost:8080/api/turnos-caja/abrir \
  -H "Authorization: Bearer $CAJERO" \
  -H "Content-Type: application/json" \
  -d '{"montoInicial": 100.00}'
```

Guarda el `turnoCajaId` de la respuesta. Solo puede haber un turno abierto.

### Paso 4 — Crear un cliente (opcional)

Si no envías `clienteId`, la venta queda como **Consumidor Final**.

```bash
curl -X POST http://localhost:8080/api/clientes \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"documento": "20123456789", "nombre": "Javier Pérez"}'
```

### Paso 5 — Consultar productos

```bash
curl "http://localhost:8080/api/productos?q=agua" \
  -H "Authorization: Bearer $CAJERO"
```

Necesitas los `productoId` y el `precioVenta`. Recuerda que los precios son **sin impuesto**.

### Paso 6 — Registrar la venta

Supongamos dos productos:

- `BEB-001` a `2000.00` × 2 = `4000.00`
- `BEB-002` a `3000.00` × 1 = `3000.00`
- Total = `7000.00`
- Pagos: `3500.00` en efectivo + `3500.00` con tarjeta

```bash
curl -X POST http://localhost:8080/api/ventas \
  -H "Authorization: Bearer $CAJERO" \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": "<CLIENTE_ID>",
    "items": [
      {"productoId": "<BEB-001_ID>", "cantidad": 2},
      {"productoId": "<BEB-002_ID>", "cantidad": 1}
    ],
    "pagos": [
      {"metodoPagoId": "<EFECTIVO_ID>", "monto": 3500.00, "montoRecibido": 4000.00},
      {"metodoPagoId": "<TARJETA_ID>", "monto": 3500.00, "referencia": "REF-1"}
    ]
  }'
```

La respuesta incluye `numeroTicket` (por ejemplo `TICK-000001`), totales, detalles y pagos.
En el ejemplo, el pago en efectivo devuelve `cambioEntregado: 500.00`; el pago con tarjeta
devuelve `montoRecibido: null` y `cambioEntregado: 0.00`.
Si los pagos no suman el total, la API responde `400`.

### Paso 7 — Consultar la venta

```bash
curl http://localhost:8080/api/ventas/ticket/TICK-000001 \
  -H "Authorization: Bearer $CAJERO"
```

### Paso 8 — Ver reportes (solo admin)

```bash
curl "http://localhost:8080/api/reportes/resumen-ventas" \
  -H "Authorization: Bearer $ADMIN"

curl "http://localhost:8080/api/reportes/productos-mas-vendidos?limite=5" \
  -H "Authorization: Bearer $ADMIN"

curl "http://localhost:8080/api/reportes/ventas-por-dia?desde=2026-12-01&hasta=2026-12-31" \
  -H "Authorization: Bearer $ADMIN"

curl "http://localhost:8080/api/reportes/cierre-turno/<TURNO_CAJA_ID>" \
  -H "Authorization: Bearer $ADMIN"
```

### Paso 9 — Anular una venta (opcional, solo Administrador)

Solo se puede anular mientras el turno siga abierto. La operación repone el stock y deja
auditoría; no reintegra pagos automáticamente.

```bash
curl -X POST http://localhost:8080/api/ventas/<VENTA_ID>/anular \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"motivo": "Cliente devolvió el producto"}'
```

Después de anular, la venta queda fuera de los reportes y del efectivo esperado del turno.

### Paso 10 — Cerrar el turno

El sistema calcula `montoFinalSistema = montoInicial + efectivo cobrado`. Si abriste con
`100.00` y cobraste `3500.00` en efectivo, el esperado es `3600.00`.

```bash
curl -X PUT http://localhost:8080/api/turnos-caja/<TURNO_CAJA_ID>/cerrar \
  -H "Authorization: Bearer $CAJERO" \
  -H "Content-Type: application/json" \
  -d '{"montoFinalReal": 3600.00}'
```

La respuesta incluye `diferencia = montoFinalReal − montoFinalSistema`. `0.00` significa
que la caja cuadró.

> El turno debe estar abierto para vender. Si intentas vender sin turno, recibes `400`.

---

## 8. Referencia de endpoints

### Convenciones generales

- Base URL local: `http://localhost:8080`.
- Todos los endpoints, salvo `POST /api/auth/login`, `/scalar`, `/v3/api-docs` y
  `/actuator/health`, requieren `Authorization: Bearer <token>`.
- Los listados paginados aceptan `page` (desde 0), `size` (máximo 100) y `q` para búsqueda.
- Los catálogos devuelven solo activos por defecto; usa `incluirInactivos=true`.
- Las fechas de reportes son `YYYY-MM-DD` inclusivas.
- Los errores tienen el formato:

  ```json
  {
    "status": 400,
    "errors": ["sku: SKU es obligatorio."]
  }
  ```

### Autenticación

Base: `/api/auth`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/auth/login` | Valida email/contraseña y emite un JWT | `200`, `400`, `401` |

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@pos.local","password":"admin123"}'
```

Respuesta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEnSegundos": 28800,
  "usuarioId": "…",
  "nombre": "Administrador",
  "email": "admin@pos.local",
  "rol": "Administrador"
}
```

### Roles

Base: `/api/roles` · solo `Administrador`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/roles` | Crear rol | `201`, `400`, `409` |
| `GET` | `/api/roles?q=&incluirInactivos=&page=&size=` | Listar roles | `200` |
| `GET` | `/api/roles/{rolId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/roles/{rolId}` | Actualizar (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/roles/{rolId}` | Borrado lógico | `204`, `404` |

```json
{"nombre": "Supervisor"}
```

### Usuarios

Base: `/api/usuarios` · solo `Administrador`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/usuarios` | Crear usuario | `201`, `400`, `404`, `409` |
| `GET` | `/api/usuarios?q=&incluirInactivos=&page=&size=` | Listar usuarios | `200` |
| `GET` | `/api/usuarios/{usuarioId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/usuarios/{usuarioId}` | Actualizar (`password` y `estaActivo` opcionales) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/usuarios/{usuarioId}` | Borrado lógico | `204`, `404` |

```json
{
  "nombre": "Cajero Demo",
  "email": "cajero@pos.local",
  "password": "cajero123",
  "rolId": "…"
}
```

La contraseña se hashea con BCrypt y nunca se devuelve en las respuestas.

### Productos

Base: `/api/productos`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/productos` | Crear producto | `201`, `400`, `404`, `409` |
| `GET` | `/api/productos?q=&incluirInactivos=&page=&size=` | Listar y buscar por nombre/SKU/código | `200` |
| `GET` | `/api/productos/{productoId}` | Buscar por id | `200`, `404` |
| `GET` | `/api/productos/sku/{sku}` | Buscar por SKU exacto | `200`, `404` |
| `GET` | `/api/productos/codigo-barras/{codigoBarras}` | Buscar por código de barras | `200`, `404` |
| `GET` | `/api/productos/nombre/{nombre}` | Buscar por nombre exacto | `200`, `404` |
| `PUT` | `/api/productos/{productoId}` | Actualizar (`mostrarEnPos` y `estaActivo` opcionales) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/productos/{productoId}` | Borrado lógico | `204`, `404` |

```json
{
  "sku": "BEB-011",
  "codigoBarras": "7501000000011",
  "nombre": "Agua Saborizada 600 ml",
  "descripcion": "Bebida saborizada",
  "categoriaId": "11111111-1111-1111-1111-111111111111",
  "marcaId": "22222222-2222-2222-2222-222222222222",
  "proveedorId": "33333333-3333-3333-3333-333333333333",
  "presentacion": "Botella 600 ml",
  "precioCompra": 1500.00,
  "precioVenta": 2500.00,
  "tasaImpuesto": 0.00,
  "stockActual": 50,
  "stockMinimo": 10,
  "descuentoPorcentaje": 0.00
}
```

- `precioCompra` y `precioVenta` deben ser mayores a `0`.
- `tasaImpuesto` y `descuentoPorcentaje` van entre `0` y `100`.
- `marcaId` y `proveedorId` son opcionales; `categoriaId` es obligatorio.
- Al crear, el producto queda activo y visible en POS.

### Categorías

Base: `/api/categorias`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/categorias` | Crear | `201`, `400`, `409` |
| `GET` | `/api/categorias?q=&incluirInactivos=&page=&size=` | Listar | `200` |
| `GET` | `/api/categorias/{categoriaId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/categorias/{categoriaId}` | Actualizar (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/categorias/{categoriaId}` | Borrado lógico | `204`, `404` |

```json
{"nombre": "Bebidas"}
```

### Marcas

Base: `/api/marcas` — mismas rutas y reglas que categorías.

```json
{"nombre": "Coca-Cola"}
```

### Proveedores

Base: `/api/proveedores`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/proveedores` | Crear | `201`, `400`, `409` |
| `GET` | `/api/proveedores?q=&incluirInactivos=&page=&size=` | Listar | `200` |
| `GET` | `/api/proveedores/{proveedorId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/proveedores/{proveedorId}` | Actualizar (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/proveedores/{proveedorId}` | Borrado lógico | `204`, `404` |

```json
{
  "nombre": "Proveedor Demo",
  "documentoFiscal": "123456789",
  "direccion": "Calle 123 #45-67",
  "telefono": "3001234567",
  "email": "proveedor.demo@example.com",
  "contacto": "Juan Pérez"
}
```

### Clientes

Base: `/api/clientes`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/clientes` | Crear | `201`, `400`, `409` |
| `GET` | `/api/clientes?q=&incluirInactivos=&page=&size=` | Buscar por nombre, documento, email o teléfono | `200` |
| `GET` | `/api/clientes/{clienteId}` | Buscar por id | `200`, `404` |
| `GET` | `/api/clientes/documento/{documento}` | Buscar por documento exacto | `200`, `404` |
| `PUT` | `/api/clientes/{clienteId}` | Actualizar (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/clientes/{clienteId}` | Borrado lógico | `204`, `404` |

```json
{
  "documento": "20123456789",
  "nombre": "Javier Pérez",
  "direccion": "Av. Siempre Viva 742",
  "telefono": "+54 11 5555-5555",
  "email": "javier@pos.local"
}
```

- `documento` y `nombre` son obligatorios.
- El documento se guarda en mayúsculas; el email en minúsculas.
- Los campos opcionales vacíos se guardan como `null`.

### Movimientos de stock (Kardex)

Base: `/api/movimientos-stock`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/movimientos-stock` | Registrar entrada, salida o ajuste | `201`, `400`, `404` |
| `GET` | `/api/movimientos-stock?productoId=&tipo=&q=&page=&size=` | Listar el Kardex | `200` |
| `GET` | `/api/movimientos-stock/{movimientoId}` | Buscar por id | `200`, `404` |

```json
{
  "productoId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
  "tipo": "ENTRADA",
  "cantidad": 20,
  "motivo": "Compra proveedor"
}
```

| Tipo | Efecto |
|---|---|
| `ENTRADA` | Suma `cantidad` al stock |
| `SALIDA` | Resta `cantidad`; falla si no hay stock suficiente |
| `AJUSTE` | Fija el stock exactamente en `cantidad` (puede ser `0`) |

- `tipo` no distingue mayúsculas.
- Los movimientos son **inmutables**: no hay `PUT` ni `DELETE`.
- La operación es transaccional y bloquea la fila del producto.

### Caja y turnos

Base: `/api/turnos-caja`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/turnos-caja/abrir` | Abrir turno para el usuario autenticado | `201`, `400`, `404` |
| `PUT` | `/api/turnos-caja/{turnoCajaId}/cerrar` | Cerrar con el efectivo contado | `200`, `400`, `403`, `404` |
| `GET` | `/api/turnos-caja/abierto` | Consultar el turno abierto | `200`, `404` |
| `GET` | `/api/turnos-caja?estado=&page=&size=` | Listar turnos | `200` |
| `GET` | `/api/turnos-caja/{turnoCajaId}` | Buscar por id | `200`, `404` |

```json
{"montoInicial": 100.00}
```

```json
{"montoFinalReal": 3600.00}
```

- Solo existe **un turno abierto** a la vez.
- El usuario de apertura se toma del token.
- Cierra el autor o un `Administrador`; otro usuario recibe `403`.
- `diferencia = montoFinalReal − montoFinalSistema`.
- Mientras está abierto, los montos finales son `null`.

### Métodos de pago

Base: `/api/metodos-pago`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/metodos-pago` | Listar métodos activos | `200` |

Vienen precargados por Liquibase: `Efectivo`, `Tarjeta` y `Transferencia`.

### Ventas

Base: `/api/ventas`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/ventas` | Registrar una venta completa | `201`, `400`, `404` |
| `POST` | `/api/ventas/{ventaId}/anular` | Anular una venta de un turno abierto | `200`, `400`, `403`, `404` |
| `GET` | `/api/ventas?q=&estado=&turnoCajaId=&clienteId=&page=&size=` | Listar ventas | `200` |
| `GET` | `/api/ventas/{ventaId}` | Buscar por id | `200`, `404` |
| `GET` | `/api/ventas/ticket/{numeroTicket}` | Buscar por ticket | `200`, `404` |

```json
{
  "clienteId": "…",
  "items": [
    {"productoId": "…", "cantidad": 2}
  ],
  "pagos": [
    {"metodoPagoId": "…", "monto": 3500.00, "montoRecibido": 4000.00},
    {"metodoPagoId": "…", "monto": 3500.00, "referencia": "REF-1"}
  ]
}
```

- El servidor calcula precios, descuentos, impuestos y total.
- Los pagos deben sumar **exactamente** el total.
- `montoRecibido` es opcional y **solo** aplica a efectivo:
  - si se omite, se asume pago exacto (`cambioEntregado = 0.00`);
  - si es mayor al `monto`, el backend calcula `cambioEntregado`;
  - si es menor, responde `400`;
  - en tarjeta/transferencia, solo se acepta si coincide con `monto`, pero no genera cambio.
- Se requiere un turno de caja abierto.
- Si un producto no tiene stock, la venta completa falla (`400`).
- La venta descuenta stock y registra movimientos `SALIDA` en el Kardex.

Fragmento de respuesta:

```json
"pagos": [
  {
    "pagoId": "…",
    "metodoPagoId": "…",
    "metodoPagoNombre": "Efectivo",
    "monto": 3500.00,
    "montoRecibido": 4000.00,
    "cambioEntregado": 500.00,
    "referencia": null
  },
  {
    "pagoId": "…",
    "metodoPagoId": "…",
    "metodoPagoNombre": "Tarjeta",
    "monto": 3500.00,
    "montoRecibido": null,
    "cambioEntregado": 0.00,
    "referencia": "REF-1"
  }
]
```

#### Anular una venta

```bash
curl -X POST http://localhost:8080/api/ventas/<VENTA_ID>/anular \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"motivo": "Cliente devolvió el producto"}'
```

Reglas:

- Solo un `Administrador` puede anular (`403` en caso contrario).
- Solo se anulan ventas en estado `Completada`.
- El turno de la venta debe seguir **abierto**; si ya se cerró, responde `400`.
- El motivo es obligatorio (`400` si falta).
- La operación repone el stock y registra una `ENTRADA` en el Kardex con motivo
  `Anulación TICK-XXXXXX`.
- No borra la venta, el detalle ni los pagos: conserva el historial y marca
  `estado = Anulada` con `fechaAnulacion`, `usuarioAnulacionId` y `motivoAnulacion`.
- Los reportes y el cierre de caja excluyen automáticamente las ventas anuladas.

### Reportes

Base: `/api/reportes` · solo `Administrador`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/reportes/resumen-ventas?desde=&hasta=` | Totales y ticket promedio | `200` |
| `GET` | `/api/reportes/ventas-por-metodo-pago?desde=&hasta=` | Monto y cantidad por método | `200` |
| `GET` | `/api/reportes/productos-mas-vendidos?desde=&hasta=&limite=10` | Ranking por unidades | `200` |
| `GET` | `/api/reportes/stock-bajo` | Productos en o bajo el mínimo | `200` |
| `GET` | `/api/reportes/cierre-turno/{turnoCajaId}` | Ventas, efectivo y arqueo de un turno | `200`, `404` |
| `GET` | `/api/reportes/ventas-por-dia?desde=&hasta=` | Totales agrupados por día | `200` |

- Si omites `desde` y `hasta`, se usa el día actual.
- Solo cuentan ventas `Completada`.
- `limite` se ajusta entre 1 y 50 (10 por defecto).
- `cierre-turno` incluye `efectivoEsperado = montoInicial + totalEfectivo`.
- `ventas-por-dia` devuelve una fila por día con ventas.

Respuesta de `resumen-ventas`:

```json
{
  "cantidadVentas": 1,
  "subtotal": 7000.00,
  "totalDescuentos": 0.00,
  "totalImpuestos": 0.00,
  "total": 7000.00,
  "ticketPromedio": 7000.00
}
```

### Códigos de error

| Código | Causa |
|---|---|
| `400` | Validación, JSON mal formado, parámetro inválido, rango de fechas invertido, stock insuficiente, pagos que no suman, regla de negocio |
| `401` | Credenciales inválidas, token ausente, expirado o inválido |
| `403` | Sin rol suficiente o intento de operar sobre un recurso ajeno |
| `404` | Recurso inexistente o ruta desconocida |
| `405` | Método HTTP no soportado |
| `409` | Duplicado (SKU, código de barras, nombre, documento, email) o conflicto de integridad |
| `415` | `Content-Type` no soportado |
| `500` | Error no controlado |

---

## 9. Datos de prueba

Los scripts de `scripts/` son idempotentes y se ejecutan contra el contenedor.

### Catálogos + 10 productos

```bash
docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  -f - < scripts/seed-datos-prueba.sql
```

### Por etapas

```bash
# Categoría, marca y proveedor
docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  -f - < scripts/seed-catalogos.sql

# 10 productos que usan esos catálogos
docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  -f - < scripts/seed-productos.sql
```

### Usuarios de prueba

Solo el administrador se crea automáticamente al arrancar. Los cajeros se crean por API.

| Usuario | Contraseña | Rol | Origen |
|---|---|---|---|
| `admin@pos.local` | `admin123` | `Administrador` | Bootstrap al arrancar (`ADMIN_EMAIL` / `ADMIN_PASSWORD`) |
| `cajero@pos.local` | `cajero123` | `Cajero` | Se crea con `POST /api/usuarios` (ejemplo abajo) |

> Cambiar `ADMIN_PASSWORD` solo afecta la **creación** del admin. Si el usuario ya existe, la
> contraseña no se actualiza. Las contraseñas se guardan hasheadas con BCrypt.

### UUIDs de ejemplo

| Entidad | UUID | Nombre |
|---|---|---|
| Categoría | `11111111-1111-1111-1111-111111111111` | Bebidas |
| Marca | `22222222-2222-2222-2222-222222222222` | Marca Demo |
| Proveedor | `33333333-3333-3333-3333-333333333333` | Proveedor Demo |
| Efectivo | `44444444-4444-4444-4444-444444444441` | Efectivo |
| Tarjeta | `44444444-4444-4444-4444-444444444442` | Tarjeta |
| Transferencia | `44444444-4444-4444-4444-444444444443` | Transferencia |

### Productos de ejemplo

Los scripts crean estos 10 productos con UUID fijos. El stock es el valor **inicial**; cambia
después de ventas, anulaciones o movimientos de Kardex.

| SKU | `productoId` | Nombre | Precio venta | Stock inicial | Descuento |
|---|---|---|---|---|---|
| `BEB-001` | `a0000000-0000-0000-0000-000000000001` | Agua Cristal 600 ml | `2000.00` | 120 | 0% |
| `BEB-002` | `a0000000-0000-0000-0000-000000000002` | Coca-Cola 400 ml | `3000.00` | 80 | 0% |
| `BEB-003` | `a0000000-0000-0000-0000-000000000003` | Pepsi 400 ml | `2900.00` | 60 | 5% |
| `BEB-004` | `a0000000-0000-0000-0000-000000000004` | Jugo Hit Naranja 500 ml | `3500.00` | 40 | 0% |
| `BEB-005` | `a0000000-0000-0000-0000-000000000005` | Gatorade Azul 500 ml | `4000.00` | 50 | 0% |
| `BEB-006` | `a0000000-0000-0000-0000-000000000006` | Red Bull 250 ml | `6500.00` | 36 | 0% |
| `BEB-007` | `a0000000-0000-0000-0000-000000000007` | Leche Entera 1 L | `4200.00` | 48 | 0% |
| `BEB-008` | `a0000000-0000-0000-0000-000000000008` | Café Molido 250 g | `10500.00` | 30 | 0% |
| `BEB-009` | `a0000000-0000-0000-0000-000000000009` | Té Verde 25 sobres | `6200.00` | 25 | 0% |
| `BEB-010` | `a0000000-0000-0000-0000-000000000010` | Agua con Gas 1.5 L | `2500.00` | 70 | 0% |

Los precios son **sin impuesto**. Todos los productos de ejemplo tienen `tasa_impuesto = 0`
salvo que se modifiquen; `BEB-003` tiene descuento del 5 %.

### Verificar

```bash
docker exec pos-postgres psql -U postgres -d pos_db -c \
  "SELECT COUNT(*) AS categorias FROM categorias; \
   SELECT COUNT(*) AS marcas FROM marcas; \
   SELECT COUNT(*) AS proveedores FROM proveedores; \
   SELECT COUNT(*) AS productos FROM productos;"

docker exec pos-postgres psql -U postgres -d pos_db -c \
  "SELECT sku, producto_id, nombre, precio_venta, stock_actual
   FROM productos ORDER BY sku;"
```

---

## 10. Pruebas

```bash
./mvnw test
```

- Requiere PostgreSQL levantado (`docker compose up -d`), porque `ApiApplicationTests`
  carga el contexto real y aplica Liquibase.
- Resultado esperado: **116 pruebas, 0 fallos**.

### Qué cubre cada prueba

| Clase | Qué valida |
|---|---|
| `ProductoTest` | Reglas de stock: reposición, agregar, descontar y ajustar |
| `CatalogosUseCaseTest` | Normalización, duplicados y estado en categorías/marcas/proveedores |
| `ClienteUseCaseTest` | Documento/email normalizados, duplicados, 404 y búsqueda |
| `MovimientoStockUseCaseTest` | Entradas, salidas, ajustes, stock insuficiente y tipos |
| `TurnoCajaTest` | Apertura, cierre, diferencia y montos inválidos |
| `TurnoCajaUseCaseTest` | Un solo turno abierto, permisos de cierre y efectivo |
| `VentaTest` | Pagos que suman el total, estados y reglas de anulación |
| `PagoTest` | Cálculo del cambio en efectivo, pago exacto y pagos sin cambio |
| `VentaUseCaseTest` | Impuestos, descuentos, pagos mixtos, cambio de efectivo, stock y turno |
| `AnularVentaUseCaseTest` | Permisos, turno abierto, reposición de stock, Kardex y auditoría |
| `ResumenVentasTest` | Ticket promedio y caso sin ventas |
| `ReporteUseCaseTest` | Rangos, límites, ventas por día y cierre de turno |
| `SeguridadUseCaseTest` | Usuarios, roles, BCrypt y duplicados |
| `ApiApplicationTests` | Arranque, Liquibase y bootstrap de seguridad |

### Prueba manual rápida

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/scalar
curl http://localhost:8080/v3/api-docs
```

### Guía completa de pruebas manuales (copy/paste)

> **Requisitos:** base recién inicializada, script de datos de ejemplo cargado y `jq`
> instalado. Si ya existen ventas, turnos o clientes, los IDs y totales pueden variar;
> ajusta los valores o reinicia la base (paso 12). Los ejemplos usan `jq`; sin él, copia los
> valores de las respuestas JSON.

Esta guía cubre todos los módulos con datos concretos. Usa `jq` para extraer IDs y tokens;
si no lo tienes, puedes usar `python3` o copiar los valores de las respuestas.

#### 0) Preparación

En una terminal levanta la base y la aplicación:

```bash
docker compose up -d
./mvnw spring-boot:run
```

En otra terminal carga los datos de ejemplo y ejecuta los `curl`:

```bash
# Categoría, marca, proveedor y 10 productos
docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  -f - < scripts/seed-datos-prueba.sql
```

Variables usadas en los ejemplos:

```bash
BASE=http://localhost:8080
ADMIN_EMAIL=admin@pos.local
ADMIN_PASSWORD=admin123
CAJERO_EMAIL=cajero@pos.local
CAJERO_PASSWORD=cajero123
```

#### 1) Login del administrador

```bash
ADMIN=$(curl -s -X POST "$BASE/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\"}" \
  | jq -r .token)

echo "$ADMIN" | cut -c1-25
```

Esperado: `200` y un token que empieza con `eyJ...`.

#### 2) Crear un cajero

Primero obtén el `rolId` de `Cajero`:

```bash
ROL_CAJERO=$(curl -s "$BASE/api/roles?incluirInactivos=false" \
  -H "Authorization: Bearer $ADMIN" \
  | jq -r '.contenido[] | select(.nombre == "Cajero") | .rolId')

echo "$ROL_CAJERO"
```

Crea el usuario:

```bash
curl -i -X POST "$BASE/api/usuarios" \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d "{
    \"nombre\": \"Cajero Demo\",
    \"email\": \"$CAJERO_EMAIL\",
    \"password\": \"$CAJERO_PASSWORD\",
    \"rolId\": \"$ROL_CAJERO\"
  }"
```

Esperado: `201`. Si responde `409`, el cajero ya existe; puedes continuar.

#### 3) Login del cajero

```bash
CAJERO=$(curl -s -X POST "$BASE/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$CAJERO_EMAIL\",\"password\":\"$CAJERO_PASSWORD\"}" \
  | jq -r .token)
```

#### 4) Crear un cliente

```bash
CLIENTE_RESP=$(curl -s -X POST "$BASE/api/clientes" \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"documento":"20123456789","nombre":"Cliente Prueba"}')

CLIENTE=$(echo "$CLIENTE_RESP" | jq -r .clienteId)
echo "$CLIENTE"
```

Si el documento ya existe (`409`), búscalo:

```bash
CLIENTE=$(curl -s "$BASE/api/clientes/documento/20123456789" \
  -H "Authorization: Bearer $ADMIN" | jq -r .clienteId)
```

#### 5) Abrir el turno de caja

```bash
TURNO_RESP=$(curl -s -X POST "$BASE/api/turnos-caja/abrir" \
  -H "Authorization: Bearer $CAJERO" \
  -H "Content-Type: application/json" \
  -d '{"montoInicial":100.00}')

TURNO=$(echo "$TURNO_RESP" | jq -r .turnoCajaId)
echo "$TURNO"
```

Si responde `400` porque ya hay un turno abierto, usa el actual:

```bash
TURNO=$(curl -s "$BASE/api/turnos-caja/abierto" \
  -H "Authorization: Bearer $CAJERO" | jq -r .turnoCajaId)
```

#### 6) Crear una venta

Usamos:

- `BEB-001` × 2 = `4000.00`
- `BEB-002` × 1 = `3000.00`
- Total = `7000.00`
- Pagos: `3500.00` efectivo + `3500.00` tarjeta

```bash
VENTA_RESP=$(curl -s -X POST "$BASE/api/ventas" \
  -H "Authorization: Bearer $CAJERO" \
  -H "Content-Type: application/json" \
  -d "{
    \"clienteId\": \"$CLIENTE\",
    \"items\": [
      {\"productoId\": \"a0000000-0000-0000-0000-000000000001\", \"cantidad\": 2},
      {\"productoId\": \"a0000000-0000-0000-0000-000000000002\", \"cantidad\": 1}
    ],
    \"pagos\": [
      {\"metodoPagoId\": \"44444444-4444-4444-4444-444444444441\", \"monto\": 3500.00, \"montoRecibido\": 4000.00},
      {\"metodoPagoId\": \"44444444-4444-4444-4444-444444444442\", \"monto\": 3500.00, \"referencia\": \"REF-1\"}
    ]
  }")

VENTA=$(echo "$VENTA_RESP" | jq -r .ventaId)
TICKET=$(echo "$VENTA_RESP" | jq -r .numeroTicket)
echo "venta=$VENTA ticket=$TICKET"
```

Esperado: `201`, `estado = Completada`, `total = 7000.00` y, en el pago en efectivo,
`montoRecibido = 4000.00` con `cambioEntregado = 500.00`. El pago con tarjeta conserva
`montoRecibido = null` y `cambioEntregado = 0.00`.

#### 7) Consultar la venta

```bash
curl -s "$BASE/api/ventas/$VENTA" \
  -H "Authorization: Bearer $CAJERO" | jq '{numeroTicket, estado, total, detalles, pagos}'

curl -s "$BASE/api/ventas/ticket/$TICKET" \
  -H "Authorization: Bearer $CAJERO" | jq '{numeroTicket, estado, total}'

curl -s "$BASE/api/ventas?estado=Completada&turnoCajaId=$TURNO" \
  -H "Authorization: Bearer $CAJERO" | jq '{totalElementos, contenido}'
```

#### 8) Reportes (solo administrador)

```bash
curl -s "$BASE/api/reportes/resumen-ventas" \
  -H "Authorization: Bearer $ADMIN" | jq

curl -s "$BASE/api/reportes/ventas-por-metodo-pago" \
  -H "Authorization: Bearer $ADMIN" | jq

curl -s "$BASE/api/reportes/productos-mas-vendidos?limite=5" \
  -H "Authorization: Bearer $ADMIN" | jq

curl -s "$BASE/api/reportes/stock-bajo" \
  -H "Authorization: Bearer $ADMIN" | jq

curl -s "$BASE/api/reportes/cierre-turno/$TURNO" \
  -H "Authorization: Bearer $ADMIN" | jq

curl -s "$BASE/api/reportes/ventas-por-dia" \
  -H "Authorization: Bearer $ADMIN" | jq
```

Comprueba que `resumen-ventas.total` incluye los `7000.00` de la venta y que
`cierre-turno.totalEfectivo` es `3500.00`.

#### 9) Anular la venta (solo administrador)

```bash
curl -i -X POST "$BASE/api/ventas/$VENTA/anular" \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"motivo":"Prueba manual de anulación"}'
```

Esperado: `200`, `estado = Anulada`, `motivoAnulacion`, `fechaAnulacion` y
`usuarioAnulacionId`.

Verifica el stock y el Kardex:

```bash
curl -s "$BASE/api/productos/a0000000-0000-0000-0000-000000000001" \
  -H "Authorization: Bearer $CAJERO" | jq '{sku, stockActual}'

curl -s "$BASE/api/movimientos-stock?productoId=a0000000-0000-0000-0000-000000000001&page=0&size=5" \
  -H "Authorization: Bearer $CAJERO" | jq '.contenido[] | {tipo, cantidad, motivo, ventaId}'
```

Esperado: el stock vuelve a `120` y aparecen dos movimientos, `SALIDA` (venta) y `ENTRADA`
(anulación).

Vuelve a consultar el resumen: la venta anulada ya no suma.

```bash
curl -s "$BASE/api/reportes/resumen-ventas" \
  -H "Authorization: Bearer $ADMIN" | jq '.total'
```

#### 10) Cerrar el turno

Si anulaste la única venta, el efectivo esperado es el monto inicial (`100.00`):

```bash
curl -s -X PUT "$BASE/api/turnos-caja/$TURNO/cerrar" \
  -H "Authorization: Bearer $CAJERO" \
  -H "Content-Type: application/json" \
  -d '{"montoFinalReal":100.00}' \
  | jq '{montoInicial, montoFinalSistema, montoFinalReal, diferencia, estado}'
```

Si **no** anulaste la venta, el efectivo esperado es `100.00 + 3500.00 = 3600.00`; usa ese
valor en `montoFinalReal`.

#### 11) Casos de error esperados

| Caso | Comando | Código |
|---|---|---|
| Sin token | `curl -i "$BASE/api/productos"` | `401` |
| Cajero en reportes | `curl -i "$BASE/api/reportes/resumen-ventas" -H "Authorization: Bearer $CAJERO"` | `403` |
| Recurso inexistente | `curl -i "$BASE/api/productos/99999999-9999-9999-9999-999999999999" -H "Authorization: Bearer $ADMIN"` | `404` |
| Ruta inexistente | `curl -i "$BASE/api/no-existe" -H "Authorization: Bearer $ADMIN"` | `404` |
| Método no permitido | `curl -i -X DELETE "$BASE/api/productos" -H "Authorization: Bearer $ADMIN"` | `405` |
| JSON mal formado | `curl -i -X POST "$BASE/api/categorias" -H "Authorization: Bearer $ADMIN" -H "Content-Type: application/json" -d '{bad'` | `400` |
| Content-Type no soportado | `curl -i -X POST "$BASE/api/categorias" -H "Authorization: Bearer $ADMIN" -H "Content-Type: text/plain" -d 'texto'` | `415` |
| Documento duplicado | Crear dos veces el mismo cliente | `409` |
| Pagos que no suman | Venta con `pagos` por un monto distinto al total | `400` |
| Efectivo insuficiente | Venta en efectivo con `montoRecibido` menor a `monto` | `400` |
| Cambio en tarjeta | Venta con tarjeta y `montoRecibido` distinto a `monto` | `400` |
| Anular venta de turno cerrado | Crear una venta, cerrar el turno y luego intentar anularla | `400` |
| Cajero anula venta | `POST /api/ventas/{id}/anular` con token de cajero | `403` |

#### 12) Limpieza y repetición

Los ejemplos crean un cliente, un cajero, un turno y una venta. Para repetir desde cero:

```bash
# Destructivo: elimina todos los datos y vuelve a crear el esquema
docker compose down -v
docker compose up -d
./mvnw spring-boot:run
```

También puedes usar un documento de cliente distinto en cada corrida y dejar los datos de
prueba. No borres datos de producción con estos comandos.

#### 13) Patrón para CRUD de catálogos

El mismo patrón aplica a categorías, marcas, proveedores, clientes, roles y usuarios.

```bash
# Crear
CATEGORIA=$(curl -s -X POST "$BASE/api/categorias" \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Categoría Prueba"}' | jq -r .categoriaId)

# Consultar
curl -s "$BASE/api/categorias/$CATEGORIA" \
  -H "Authorization: Bearer $ADMIN" | jq

# Actualizar
curl -s -X PUT "$BASE/api/categorias/$CATEGORIA" \
  -H "Authorization: Bearer $ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Categoría Prueba Editada","estaActivo":true}' | jq

# Listar
curl -s "$BASE/api/categorias?q=Prueba&incluirInactivos=true" \
  -H "Authorization: Bearer $ADMIN" | jq

# Borrado lógico
curl -i -X DELETE "$BASE/api/categorias/$CATEGORIA" \
  -H "Authorization: Bearer $ADMIN"
```

Para probar duplicados, crea dos veces la misma categoría: el segundo `POST` responde `409`.
Para inventario, usa `POST /api/movimientos-stock` con `tipo = ENTRADA`, `SALIDA` o `AJUSTE`.

---

## 11. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Connection refused` a PostgreSQL | El contenedor no está corriendo | `docker compose up -d` |
| `password authentication failed` | Credenciales distintas | Revisa `DB_USERNAME` / `DB_PASSWORD` |
| `Schema-validation: missing table` | Migraciones no aplicadas o base incorrecta | Revisa el arranque; Liquibase debe aplicar `001`–`009` |
| `Liquibase checksum validation failed` | Se editó un changeset ya aplicado | Crea un changeset nuevo; no edites los aplicados |
| `/scalar` responde `404` | Proceso viejo sin la dependencia de Scalar | Detén y vuelve a arrancar la app (`./mvnw clean spring-boot:run`) |
| `/scalar` carga sin estilos | Falta `/scalar/scalar.js` o bloqueo de red | Verifica que `/scalar/scalar.js` responda `200` |
| `401` en todos los endpoints | Falta el token o expiró | Vuelve a hacer login y envía `Authorization: Bearer` |
| `403` en reportes | El usuario no es `Administrador` | Usa un admin o cambia el rol |
| `Port 8080 was already in use` | Otro proceso usa el puerto | Detén el proceso o usa `SERVER_PORT=8081` |
| Venta responde `400` por pagos | Los pagos no suman el total | Ajusta los montos; el total lo calcula el servidor |
| Venta responde `400` por turno | No hay turno abierto | `POST /api/turnos-caja/abrir` |
| No aparecen productos inactivos | El listado filtra activos por defecto | Agrega `incluirInactivos=true` |

### Reiniciar la base de datos desde cero

> **Cuidado:** borra todos los datos. Úsalo solo en desarrollo.

```bash
docker compose down -v
docker compose up -d
./mvnw spring-boot:run
```

Liquibase volverá a crear el esquema y los datos iniciales.

### Ver los logs

```bash
# Si corres la app en primer plano, los logs salen en la consola.
# Si la levantaste desde el IDE, revisa la pestaña Run.
# Con perfil dev verás el SQL:
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## 12. Convenciones y contribución

### Código

- Un **caso de uso por acción** (`CrearXUseCase`, `ActualizarXUseCase`, etc.).
- El dominio no importa Spring ni JPA.
- Los controllers no contienen reglas de negocio: delegan en casos de uso.
- Los DTOs son `record` y se validan con Jakarta Validation.
- Los mappers convierten entre DTO, dominio y entidad.
- Las excepciones de negocio extienden `RecursoNoEncontradoException`,
  `RecursoDuplicadoException` o `IllegalArgumentException` según corresponda.

### Base de datos

- El esquema se versiona **solo con Liquibase**.
- Nunca edites un changeset ya aplicado; agrega uno nuevo.
- Nombra los changesets `00X-descripcion-corta.yaml` y agrégalo a
  `db.changelog-master.yaml`.
- Usa UUID como PK, `NUMERIC(10,2)` para dinero y `timestamp` para fechas.
- Mantén índices en las columnas usadas por búsquedas y FKs.

### Git

El repositorio usa ramas por fase:

```
main        ← versión estable
Develop     ← integración
feature/*   ← una rama por funcionalidad
```

Flujo sugerido:

```bash
git checkout Develop
git checkout -b feature/mi-funcionalidad
# trabajar, probar y commitear
git checkout Develop
git merge --no-ff feature/mi-funcionalidad
```

Los releases se marcan con tags, por ejemplo `v1.0.2-mvp`.

---

## 13. Glosario

| Término | Significado |
|---|---|
| **POS** | Point of Sale / punto de venta |
| **SKU** | Código interno único de un producto |
| **Kardex** | Historial de entradas, salidas y ajustes de stock |
| **Turno de caja** | Período entre apertura y cierre de la caja |
| **Arqueo** | Conteo físico de efectivo contra lo esperado por el sistema |
| **Ticket** | Comprobante de una venta (`TICK-000001`) |
| **Consumidor Final** | Venta sin cliente identificado (`clienteId = null`) |
| **JWT** | Token firmado que identifica al usuario |
| **BCrypt** | Algoritmo de hash de contraseñas |
| **Liquibase** | Herramienta que versiona el esquema de la base |
| **Changeset** | Unidad de cambio de Liquibase |
| **DTO** | Objeto de transferencia entre la API y el cliente |
| **Puerto** | Interfaz del dominio que la infraestructura implementa |
| **Adaptador** | Implementación concreta de un puerto |
| **Paginación** | División de resultados en páginas (`page`, `size`) |
| **Descuento** | Porcentaje fijo configurado en el producto |
| **Tasa de impuesto** | Porcentaje que se suma al precio de venta |
| **Anulación** | Cambio de estado a `Anulada` con reposición de stock y auditoría |

---

## 14. Estado y limitaciones

### Estado

- 13 tablas de negocio y 9 migraciones aplicadas desde cero.
- 116 pruebas unitarias y de contexto.
- Cambio de efectivo: `montoRecibido` y `cambioEntregado` persistidos y expuestos por la API.
- Empaquetado y ejecución con `java -jar` verificados.
- Documentación interactiva con Scalar.
- Release `v1.0.3-mvp` (documentación) sobre `main`; API `1.0.2`.
- Tags: `v1.0.0-mvp` (MVP), `v1.0.1-mvp` (documentación), `v1.0.2-mvp` (anulación de ventas) y `v1.0.3-mvp` (documentación).
- Historial detallado en [`CHANGELOG.md`](CHANGELOG.md) y pendientes en
  [`docs/estado-y-pendientes.md`](docs/estado-y-pendientes.md).

### Limitaciones conocidas

- Las ventas se pueden anular solo por un `Administrador` y solo si el turno sigue abierto.
- La anulación repone stock y deja auditoría, pero no reintegra pagos ni genera notas de crédito.
- No hay devoluciones de mercancía: el único “vuelto” implementado es el cambio de efectivo.
- No hay CRUD de métodos de pago.
- No hay exportación de reportes.
- Una sola caja física (un turno abierto a la vez).
- JWT stateless: los cambios de rol aplican al renovar el token.
- `pin` reservado sin uso en la API.
- Sin pruebas de integración HTTP automatizadas (sí hay verificación manual documentada).

### Próximos pasos sugeridos

1. Devolución de pagos y notas de crédito.
2. CRUD de métodos de pago.
3. Exportación CSV de reportes.
4. Pruebas de integración con Testcontainers.
5. Multi-sucursal y multi-caja.
6. Refresh tokens o revocación de JWT.
