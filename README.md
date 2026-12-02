# API POS

API REST para la gestión de un punto de venta (POS). Implementa el CRUD de productos y de los
catálogos de categorías, marcas y proveedores, el Kardex de inventario (entradas, salidas y
ajustes de stock), la gestión de clientes, la caja con apertura y cierre de turnos, las ventas
con pagos mixtos y los reportes de ventas e inventario, además de la administración de roles y
usuarios con autenticación JWT. Incluye listado paginado con búsqueda parcial y búsquedas exactas
por SKU, código de barras y nombre, con PostgreSQL como base de datos y Liquibase como dueño del
esquema.

## Stack

| Componente | Versión / tecnología |
|---|---|
| Java | 25 |
| Spring Boot | 4.2.0 (Web MVC, Data JPA, Validation, Security) |
| Autenticación | JWT stateless (HS256) + BCrypt |
| Base de datos | PostgreSQL 16 |
| Migraciones | Liquibase |
| Documentación | springdoc-openapi + Scalar |
| Build | Maven Wrapper |
| Virtual threads | Habilitados |

## Arquitectura

El proyecto sigue una separación por capas con dependencias hacia el dominio:

```
com.pos.api
├── domain            Modelos, reglas de negocio, puertos y excepciones
├── application       Casos de uso (orquestación)
├── infrastructure    Persistencia JPA: entidades, repositorios, mappers y adaptadores
└── web               Controladores REST, DTOs, mappers y manejo de errores
```

- El dominio no depende de Spring ni de JPA.
- Los casos de uso dependen de puertos de dominio: `IProductoDomainRepositoryPort`,
  `ICategoriaRepositoryPort`, `IMarcaRepositoryPort`, `IProveedorRepositoryPort`,
  `IClienteRepositoryPort`, `IMovimientoStockRepositoryPort`, `ITurnoCajaRepositoryPort`,
  `IRolRepositoryPort`, `IUsuarioRepositoryPort`, `IPasswordHasherPort`, `IVentaRepositoryPort`,
  `IMetodoPagoRepositoryPort`, `IPagoRepositoryPort` e `IReporteRepositoryPort`.
- Los adaptadores de `infrastructure` implementan esos puertos con Spring Data JPA y
  Spring Security (BCrypt).
- `infrastructure.security` concentra la configuración de seguridad, la generación de JWT y
  el bootstrap de roles y del administrador inicial.

## Requisitos

- JDK 25
- Docker y Docker Compose
- (Opcional) Maven, aunque se recomienda usar `./mvnw`

## Puesta en marcha

1. Levantar PostgreSQL:

   ```bash
   docker compose up -d
   ```

   Contenedor: `pos-postgres` · Base de datos: `pos_db` · Puerto local: `5433`.

2. Ejecutar la aplicación (Liquibase crea el esquema al arrancar):

   ```bash
   ./mvnw spring-boot:run
   ```

3. La API queda disponible en `http://localhost:8080` y la documentación interactiva con Scalar
   en `http://localhost:8080/scalar`. El health check público está en
   `http://localhost:8080/actuator/health`.

4. Al primer arranque se crean los roles `Administrador` y `Cajero` y un usuario
   administrador (`admin@pos.local` / `admin123` por defecto). Cambia estas credenciales en
   producción con las variables de entorno de la sección siguiente.

También puedes empaquetar y ejecutar el jar:

```bash
./mvnw -DskipTests package
java -jar target/api-0.0.1-SNAPSHOT.jar
```

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@pos.local","password":"admin123"}' | jq -r .token)

curl http://localhost:8080/api/productos -H "Authorization: Bearer $TOKEN"
```

### Configuración

La conexión se define en `src/main/resources/application.yaml` y puede sobreescribirse con
variables de entorno (hay una plantilla en `.env.example`):

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/pos_db` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `postgres` |
| `JWT_SECRET` | Clave de desarrollo de 32+ bytes (cámbiala en producción) |
| `JWT_EXPIRATION_MINUTES` | `480` |
| `ADMIN_NOMBRE` | `Administrador` |
| `ADMIN_EMAIL` | `admin@pos.local` |
| `ADMIN_PASSWORD` | `admin123` |

- `spring.jpa.hibernate.ddl-auto=validate`: Hibernate solo valida el esquema, no lo modifica.
- Los cambios de esquema se agregan como changesets de Liquibase en
  `src/main/resources/db/changelog/`.
- Por defecto el SQL de Hibernate no se imprime. Para desarrollo usa el perfil `dev`:

  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
  ```

## Datos de ejemplo

Los scripts de `scripts/` son idempotentes y se ejecutan contra el contenedor.

### Script completo (recomendado para pruebas)

Puebla catálogos y productos en un solo paso:

```bash
docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  -f - < scripts/seed-datos-prueba.sql
```

### Scripts por etapa

Si prefieres cargar los datos por separado:

```bash
# 1) Una categoría, una marca y un proveedor
docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  -f - < scripts/seed-catalogos.sql

# 2) Diez productos que usan esos catálogos
docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 \
  -f - < scripts/seed-productos.sql
```

### Consultas directas (un registro por tabla)

Si solo necesitas insertar un registro de cada catálogo, ejecuta estas sentencias en orden
(desde `psql`, DBeaver o cualquier cliente SQL):

```sql
INSERT INTO categorias (categoria_id, nombre, esta_activo, fecha_alta, ultima_actualizacion)
VALUES ('11111111-1111-1111-1111-111111111111', 'Bebidas', true, NOW(), NOW());

INSERT INTO marcas (marca_id, nombre, esta_activo, fecha_alta, ultima_actualizacion)
VALUES ('22222222-2222-2222-2222-222222222222', 'Marca Demo', true, NOW(), NOW());

INSERT INTO proveedores (proveedor_id, nombre, documento_fiscal, direccion, telefono, email, contacto, esta_activo, fecha_alta, ultima_actualizacion)
VALUES (
    '33333333-3333-3333-3333-333333333333',
    'Proveedor Demo',
    '123456789',
    'Calle 123 #45-67',
    '3001234567',
    'proveedor.demo@example.com',
    'Juan Perez',
    true,
    NOW(),
    NOW()
);
```

> Si las ejecutas dos veces fallarán por clave primaria duplicada. Para hacerlas reejecutables,
> agrega `ON CONFLICT DO NOTHING;` al final de cada sentencia.

### Datos incluidos

UUID de catálogos usados por los productos de ejemplo:

| Entidad | UUID | Nombre |
|---|---|---|
| Categoría | `11111111-1111-1111-1111-111111111111` | Bebidas |
| Marca | `22222222-2222-2222-2222-222222222222` | Marca Demo |
| Proveedor | `33333333-3333-3333-3333-333333333333` | Proveedor Demo |

Productos de ejemplo (`BEB-001` a `BEB-010`), todos activos, visibles en POS y asociados a los catálogos anteriores. Un producto (`BEB-003`) incluye `descuento_porcentaje = 5.00` como caso de prueba.

Liquibase precarga los métodos de pago `Efectivo`, `Tarjeta` y `Transferencia`; no se administran por API en esta etapa.

### Verificación

```bash
docker exec pos-postgres psql -U postgres -d pos_db -c \
  "SELECT COUNT(*) AS categorias FROM categorias; \
   SELECT COUNT(*) AS marcas FROM marcas; \
   SELECT COUNT(*) AS proveedores FROM proveedores; \
   SELECT COUNT(*) AS productos FROM productos;"
```

## Endpoints

Salvo `POST /api/auth/login`, la documentación OpenAPI y las peticiones `OPTIONS`, todos los
endpoints exigen la cabecera `Authorization: Bearer <token>`. Los recursos `/api/roles/**`,
`/api/usuarios/**` y `/api/reportes/**` requieren el rol `Administrador`.

### Autenticación

Base: `/api/auth`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/auth/login` | Validar email y contraseña y emitir un JWT | `200`, `400`, `401` |

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@pos.local","password":"admin123"}'
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEnSegundos": 28800,
  "usuarioId": "fa0be86a-f810-4e1c-8c1e-cf38ae105d55",
  "nombre": "Administrador",
  "email": "admin@pos.local",
  "rol": "Administrador"
}
```

- El token es stateless y se valida en cada petición; no hay sesión ni cookie.
- El subject es el email normalizado y el claim `roles` alimenta la autorización.
- Un usuario inactivo o con un rol inactivo no puede iniciar sesión.
- Al desactivar un usuario o cambiar su rol, los tokens ya emitidos siguen siendo válidos
  hasta su expiración; para revocación inmediata habría que añadir lista de revocación.

### Roles

Base: `/api/roles` · requiere rol `Administrador`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/roles` | Crear rol | `201`, `400`, `409` |
| `GET` | `/api/roles?q=&incluirInactivos=false&page=0&size=20` | Listar roles paginados con búsqueda por nombre | `200` |
| `GET` | `/api/roles/{rolId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/roles/{rolId}` | Actualizar rol (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/roles/{rolId}` | Borrado lógico | `204`, `404` |

- El nombre es único sin distinguir mayúsculas.
- Al crear, el rol siempre queda activo.
- El borrado lógico no impide que el rol se siga mostrando en usuarios existentes.

### Usuarios

Base: `/api/usuarios` · requiere rol `Administrador`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/usuarios` | Crear usuario con contraseña hasheada | `201`, `400`, `404`, `409` |
| `GET` | `/api/usuarios?q=&incluirInactivos=false&page=0&size=20` | Listar usuarios paginados con búsqueda por nombre o email | `200` |
| `GET` | `/api/usuarios/{usuarioId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/usuarios/{usuarioId}` | Actualizar usuario; `password` y `estaActivo` son opcionales | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/usuarios/{usuarioId}` | Borrado lógico | `204`, `404` |

- El email se normaliza a minúsculas y es único.
- La contraseña se recibe en texto plano y se guarda como hash BCrypt; nunca se devuelve.
- La contraseña debe tener entre 8 y 72 caracteres (límite de BCrypt).
- El rol debe existir y estar activo.
- El campo `pin` existe en la tabla para acceso rápido en caja, pero aún no se expone en la
  API ni se usa para autenticar.

### Productos

Base: `/api/productos`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/productos` | Crear producto | `201`, `400`, `404`, `409` |
| `GET` | `/api/productos?q=&incluirInactivos=false&page=0&size=20` | Listar productos de forma paginada con búsqueda parcial | `200` |
| `GET` | `/api/productos/{productoId}` | Buscar por id | `200`, `404` |
| `GET` | `/api/productos/sku/{sku}` | Buscar por SKU | `200`, `404` |
| `GET` | `/api/productos/codigo-barras/{codigoBarras}` | Buscar por código de barras | `200`, `404` |
| `GET` | `/api/productos/nombre/{nombre}` | Buscar por nombre exacto | `200`, `404` |
| `PUT` | `/api/productos/{productoId}` | Actualizar producto | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/productos/{productoId}` | Borrado lógico | `204`, `404` |

- `q` busca de forma parcial e insensible a mayúsculas en nombre, SKU y código de barras.
- El listado devuelve solo productos activos; usa `incluirInactivos=true` para ver los desactivados.
- `size` se limita a `100`; `page` comienza en `0`.
- Al crear, el producto siempre queda con `mostrarEnPos=true` y `estaActivo=true`; el DTO de
  creación no acepta esos campos.
- En la actualización `mostrarEnPos` y `estaActivo` son opcionales y toman `true` si se omiten.

### Categorías

Base: `/api/categorias`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/categorias` | Crear categoría | `201`, `400`, `409` |
| `GET` | `/api/categorias?q=&incluirInactivos=false&page=0&size=20` | Listar categorías paginadas con búsqueda por nombre | `200` |
| `GET` | `/api/categorias/{categoriaId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/categorias/{categoriaId}` | Actualizar categoría (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/categorias/{categoriaId}` | Borrado lógico | `204`, `404` |

### Marcas

Base: `/api/marcas`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/marcas` | Crear marca | `201`, `400`, `409` |
| `GET` | `/api/marcas?q=&incluirInactivos=false&page=0&size=20` | Listar marcas paginadas con búsqueda por nombre | `200` |
| `GET` | `/api/marcas/{marcaId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/marcas/{marcaId}` | Actualizar marca (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/marcas/{marcaId}` | Borrado lógico | `204`, `404` |

### Proveedores

Base: `/api/proveedores`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/proveedores` | Crear proveedor | `201`, `400`, `409` |
| `GET` | `/api/proveedores?q=&incluirInactivos=false&page=0&size=20` | Listar proveedores paginados con búsqueda por nombre, documento o email | `200` |
| `GET` | `/api/proveedores/{proveedorId}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/proveedores/{proveedorId}` | Actualizar proveedor (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/proveedores/{proveedorId}` | Borrado lógico | `204`, `404` |

Todos los listados de catálogos devuelven solo registros activos por defecto; usa
`incluirInactivos=true` para incluir los desactivados.

### Clientes

Base: `/api/clientes`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/clientes` | Crear cliente | `201`, `400`, `409` |
| `GET` | `/api/clientes?q=&incluirInactivos=false&page=0&size=20` | Listar clientes paginados con búsqueda por nombre, documento, email o teléfono | `200` |
| `GET` | `/api/clientes/{clienteId}` | Buscar por id | `200`, `404` |
| `GET` | `/api/clientes/documento/{documento}` | Buscar por documento exacto | `200`, `404` |
| `PUT` | `/api/clientes/{clienteId}` | Actualizar cliente (`estaActivo` opcional) | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/clientes/{clienteId}` | Borrado lógico | `204`, `404` |

- `documento` es obligatorio y único; se guarda en mayúsculas y sin espacios sobrantes.
- `nombre` es obligatorio; `direccion`, `telefono` y `email` son opcionales.
- El email se normaliza a minúsculas.
- Los campos opcionales vacíos se guardan como `null`.
- El listado devuelve solo clientes activos; usa `incluirInactivos=true` para ver los desactivados.
- La actualización reemplaza los campos enviados: si se omite un dato opcional, queda `null`.

```bash
curl -X POST http://localhost:8080/api/clientes \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "documento": "20123456789",
    "nombre": "Javier Pérez",
    "direccion": "Av. Siempre Viva 742",
    "telefono": "+54 11 5555-5555",
    "email": "javier@pos.local"
  }'
```

### Movimientos de stock (Kardex)

Base: `/api/movimientos-stock`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/movimientos-stock` | Registrar entrada, salida o ajuste | `201`, `400`, `404` |
| `GET` | `/api/movimientos-stock?productoId=&tipo=&q=&page=0&size=20` | Listar el Kardex paginado, del más reciente al más antiguo | `200` |
| `GET` | `/api/movimientos-stock/{movimientoId}` | Buscar por id | `200`, `404` |

- `tipo` acepta `ENTRADA`, `SALIDA` o `AJUSTE` sin distinguir mayúsculas.
- `ENTRADA` suma `cantidad` al stock; `SALIDA` la resta y exige stock suficiente;
  `AJUSTE` fija el stock al valor contado en `cantidad`.
- `q` busca de forma parcial e insensible a mayúsculas en el motivo.
- Los movimientos son inmutables: no tienen `PUT` ni `DELETE`.
- El registro es transaccional y bloquea la fila del producto para evitar condiciones de
  carrera entre movimientos concurrentes.
- `usuario_id` ya tiene clave foránea a `usuarios`; `venta_id` seguirá sin clave foránea
  hasta que exista la tabla `ventas`.
- El `usuario_id` del movimiento se poblará con el usuario autenticado en una fase posterior;
  por ahora queda `null`.

```bash
curl -X POST http://localhost:8080/api/movimientos-stock \
  -H "Content-Type: application/json" \
  -d '{
    "productoId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
    "tipo": "ENTRADA",
    "cantidad": 20,
    "motivo": "Compra proveedor"
  }'
```

### Caja y turnos

Base: `/api/turnos-caja`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/turnos-caja/abrir` | Abrir un turno para el usuario autenticado | `201`, `400`, `404` |
| `PUT` | `/api/turnos-caja/{turnoCajaId}/cerrar` | Cerrar el turno con el efectivo contado | `200`, `400`, `403`, `404` |
| `GET` | `/api/turnos-caja/abierto` | Consultar el turno abierto | `200`, `404` |
| `GET` | `/api/turnos-caja?estado=&page=0&size=20` | Listar turnos paginados, del más reciente al más antiguo | `200` |
| `GET` | `/api/turnos-caja/{turnoCajaId}` | Buscar por id | `200`, `404` |

- Solo puede existir **un turno abierto a la vez**; un segundo intento responde `400`.
- El usuario de apertura se toma del token autenticado, no del cuerpo.
- Cerrar un turno calcula `diferencia = monto_final_real - monto_final_sistema`.
- Solo el usuario que abrió el turno o un `Administrador` pueden cerrarlo; otro usuario recibe `403`.
- Un turno cerrado no se puede volver a cerrar (`400`).
- `estado` acepta `Abierto` o `Cerrado` sin distinguir mayúsculas.
- `monto_final_sistema = monto_inicial + pagos en efectivo de las ventas completadas del turno`.

```bash
curl -X POST http://localhost:8080/api/turnos-caja/abrir \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"montoInicial": 100.00}'

curl -X PUT http://localhost:8080/api/turnos-caja/$TURNO_ID/cerrar \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"montoFinalReal": 90.50}'
```

### Métodos de pago

Base: `/api/metodos-pago`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/metodos-pago` | Listar los métodos de pago activos | `200` |

El catálogo se crea por migración y se consulta para armar los pagos de una venta.

### Ventas

Base: `/api/ventas`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/ventas` | Registrar una venta con detalle y pagos | `201`, `400`, `404` |
| `GET` | `/api/ventas?q=&estado=&turnoCajaId=&clienteId=&page=0&size=20` | Listar ventas paginadas, de la más reciente a la más antigua | `200` |
| `GET` | `/api/ventas/{ventaId}` | Buscar una venta completa por id | `200`, `404` |
| `GET` | `/api/ventas/ticket/{numeroTicket}` | Buscar una venta completa por ticket | `200`, `404` |

- El usuario y el turno se toman del token autenticado y del turno abierto; no se envían en el cuerpo.
- Los precios, descuentos e impuestos se calculan en el servidor desde el catálogo:
  `subtotal = cantidad * precio_unitario`, `descuento_item = subtotal_línea * descuento_porcentaje`,
  `total = subtotal - descuentos + impuestos`.
- Debe existir al menos un producto y un pago. Los pagos deben sumar **exactamente** el total.
- Los productos y métodos de pago deben estar activos y no se admite un producto repetido.
- El stock se bloquea y descuenta en la misma transacción; cada línea genera un movimiento
  `SALIDA` del Kardex vinculado a la venta. Si algo falla, no se guarda nada.
- El ticket se genera con la secuencia `venta_ticket_seq` en formato `TICK-000001`.
- Las ventas son inmutables en esta etapa: no hay `PUT` ni `DELETE`.
- `estado` acepta `Completada`, `Anulada` o `Pendiente` sin distinguir mayúsculas.

```bash
curl -X POST http://localhost:8080/api/ventas \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {"productoId": "a0000000-0000-0000-0000-000000000003", "cantidad": 2},
      {"productoId": "a0000000-0000-0000-0000-000000000001", "cantidad": 1}
    ],
    "pagos": [
      {"metodoPagoId": "44444444-4444-4444-4444-444444444441", "monto": 1000.00},
      {"metodoPagoId": "44444444-4444-4444-4444-444444444442", "monto": 4000.00, "referencia": "APROB-001"},
      {"metodoPagoId": "44444444-4444-4444-4444-444444444443", "monto": 2510.00, "referencia": "TRF-001"}
    ]
  }'
```

La respuesta `201` incluye la cabecera, el detalle con los precios históricos y los pagos aplicados.

### Reportes

Base: `/api/reportes` · requiere rol `Administrador`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/reportes/resumen-ventas?desde=&hasta=` | Totales y ticket promedio de ventas completadas | `200` |
| `GET` | `/api/reportes/ventas-por-metodo-pago?desde=&hasta=` | Monto y cantidad de pagos por método | `200` |
| `GET` | `/api/reportes/productos-mas-vendidos?desde=&hasta=&limite=10` | Productos ordenados por unidades vendidas | `200` |
| `GET` | `/api/reportes/stock-bajo` | Productos activos con stock en o por debajo del mínimo | `200` |
| `GET` | `/api/reportes/cierre-turno/{turnoCajaId}` | Resumen de ventas, efectivo y arqueo de un turno | `200`, `404` |
| `GET` | `/api/reportes/ventas-por-dia?desde=&hasta=` | Totales de ventas agrupados por día | `200` |

- `desde` y `hasta` son fechas `YYYY-MM-DD` inclusivas; si se omiten se usa el día actual.
- Solo se consideran ventas en estado `Completada`.
- Un rango invertido (`desde > hasta`) o una fecha con formato inválido responden `400`.
- `resumen-ventas` devuelve `cantidadVentas`, `subtotal`, `totalDescuentos`,
  `totalImpuestos`, `total` y `ticketPromedio`.
- `ventas-por-metodo-pago` ordena por monto descendente.
- `productos-mas-vendidos` ordena por unidades; `limite` se ajusta entre 1 y 50 (10 por
  defecto) y `totalVendido` es el importe neto de descuentos, sin impuestos.
- `stock-bajo` calcula `faltante = stock_minimo - stock_actual` y ordena por stock ascendente.
- `cierre-turno` incluye `cantidadVentas`, `totalVentas`, `totalEfectivo`,
  `efectivoEsperado`, los pagos por método y el arqueo. `efectivoEsperado` es
  `montoInicial + totalEfectivo`; mientras el turno está abierto, `montoFinalSistema`,
  `montoFinalReal` y `diferencia` son `null`.
- `ventas-por-dia` devuelve una fila por día con ventas dentro del rango, ordenada por fecha.

```bash
curl "http://localhost:8080/api/reportes/resumen-ventas?desde=2026-12-01&hasta=2026-12-31" \
  -H "Authorization: Bearer $TOKEN"

curl "http://localhost:8080/api/reportes/productos-mas-vendidos?desde=2026-12-01&hasta=2026-12-31&limite=5" \
  -H "Authorization: Bearer $TOKEN"

curl "http://localhost:8080/api/reportes/cierre-turno/$TURNO_ID" \
  -H "Authorization: Bearer $TOKEN"
```

```json
{
  "cantidadVentas": 1,
  "subtotal": 7800.00,
  "totalDescuentos": 290.00,
  "totalImpuestos": 0.00,
  "total": 7510.00,
  "ticketPromedio": 7510.00
}
```

### Listado paginado

```bash
curl "http://localhost:8080/api/productos?q=agua&page=0&size=10"
```

```json
{
  "contenido": [
    {
      "productoId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
      "sku": "BEB-001",
      "nombre": "Agua Mineral 600 ml",
      "precioVenta": 2500.00,
      "stockActual": 50,
      "mostrarEnPos": true,
      "estaActivo": true
    }
  ],
  "pagina": 0,
  "tamano": 10,
  "totalElementos": 1,
  "totalPaginas": 1
}
```

### Ejemplo de creación

```bash
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{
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
  }'
```

### Formato de errores

```json
{
  "status": 400,
  "errors": ["sku: SKU es obligatorio."]
}
```

| Código | Causa |
|---|---|
| `400` | Validación del DTO, cuerpo JSON mal formado, parámetro con formato inválido, rango de fechas inválido, tipo de movimiento o estado de venta inválido, stock insuficiente, venta sin turno abierto, pagos que no suman el total, producto o método de pago inactivo, u otra regla de negocio (`IllegalArgumentException`) |
| `401` | Credenciales inválidas, token ausente, expirado o inválido |
| `403` | Usuario autenticado sin el rol requerido o que intenta operar sobre un recurso ajeno |
| `404` | Producto, categoría, marca, proveedor, cliente, movimiento, turno, método de pago, venta, rol o usuario inexistente, o ruta desconocida |
| `405` | Método HTTP no soportado por el recurso |
| `409` | SKU, código de barras, nombre, documento fiscal, documento de cliente, email o nombre de rol duplicado, o conflicto de integridad en base de datos |
| `415` | `Content-Type` no soportado |
| `500` | Error no controlado |

La documentación interactiva está disponible con Scalar en `/scalar` y el documento OpenAPI
JSON en `/v3/api-docs`. El health check público está en `GET /actuator/health`.

## Trazabilidad

`TraceIdFilter` toma la cabecera `X-Trace-Id` (o genera un UUID), la agrega al MDC para los logs
y la devuelve en la respuesta. El patrón de log configurado en `application.yaml` imprime el
`traceId` de cada petición.

## Pruebas

```bash
./mvnw test
```

- `ProductoTest`: pruebas unitarias de las reglas de stock (`necesitaReposicion`,
  `agregarStock`, `descontarStock`, `ajustarStock`) sin Spring ni base de datos.
- `CatalogosUseCaseTest`: pruebas unitarias de los casos de uso de categorías, marcas y
  proveedores (normalización, duplicados y conservación de estado) con Mockito.
- `ClienteUseCaseTest`: creación y actualización de clientes, normalización de documento y
  email, duplicados, cliente inexistente y búsqueda por documento con Mockito.
- `MovimientoStockUseCaseTest`: entradas, salidas, ajustes, stock insuficiente, producto
  inexistente y validación de tipos con Mockito.
- `TurnoCajaTest`: reglas de apertura y cierre, cálculo de diferencia, montos inválidos y
  doble cierre sin Spring ni base de datos.
- `TurnoCajaUseCaseTest`: apertura, turno ya abierto, cierre por el mismo usuario o por un
  administrador, cierre ajeno (`403`), suma de efectivo de ventas, turno inexistente y filtros
  con Mockito.
- `VentaTest`: reglas de pagos que deben sumar el total y lectura del estado de venta sin
  Spring ni base de datos.
- `VentaUseCaseTest`: cálculo de descuentos e impuestos, pagos mixtos, stock insuficiente,
  venta sin turno abierto, producto o método inactivo, entidades inexistentes y producto
  repetido con Mockito.
- `ResumenVentasTest`: cálculo del ticket promedio y caso sin ventas sin Spring ni base de datos.
- `ReporteUseCaseTest`: rango de fechas inclusivo, fechas por defecto, rango invertido, límite
  de productos, ventas por día, cierre de turno inexistente y delegación de los reportes con
  Mockito.
- `SeguridadUseCaseTest`: creación y actualización de usuarios, hashing, email duplicado,
  rol inexistente o inactivo y duplicados de roles con Mockito.
- `ApiApplicationTests`: verificación de arranque del contexto, aplicación de Liquibase y
  bootstrap de roles y administrador.

## Estado del MVP

Módulos implementados:

- Catálogo: categorías, marcas, proveedores y productos con búsqueda y borrado lógico.
- Inventario: Kardex de entradas, salidas y ajustes con actualización transaccional de stock.
- Clientes: CRUD con documento único y búsqueda por documento, nombre, email o teléfono.
- Seguridad: usuarios, roles, login JWT y autorización por rol.
- Caja: apertura y cierre de turnos, con un solo turno abierto y arqueo de efectivo.
- Ventas: ticket con detalle, pagos mixtos, cálculo de impuestos/descuentos y descuento de stock.
- Reportes: resumen de ventas, ventas por método de pago, productos más vendidos, stock bajo,
  cierre por turno y ventas por día.

Alcance y limitaciones conocidas:

- Los métodos de pago (`Efectivo`, `Tarjeta`, `Transferencia`) vienen precargados por Liquibase;
  todavía no tienen CRUD por API.
- Las ventas solo se crean y consultan: no hay anulación, devolución ni notas de crédito.
- Los reportes son de solo lectura y no incluyen exportación a CSV/PDF.
- JWT es stateless: un token ya emitido conserva sus roles hasta que expira.
- El sistema asume una sola caja física (un único turno abierto a la vez).
- El campo `pin` de usuarios está reservado en la base pero no se expone en la API.

## Convenciones

- Claves primarias UUID.
- Borrado lógico con `estaActivo=false`; no se eliminan filas.
- Auditoría automática con `fecha_alta` y `ultima_actualizacion` (`@PrePersist` / `@PreUpdate`).
- El esquema se versiona únicamente con Liquibase; no se modifican tablas a mano en producción.
