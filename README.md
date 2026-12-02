# API POS

API REST para la gestión de un punto de venta (POS). Implementa el CRUD de productos y de los
catálogos de categorías, marcas y proveedores, el Kardex de inventario (entradas, salidas y
ajustes de stock), listado paginado con búsqueda parcial y búsquedas exactas por SKU, código
de barras y nombre, con PostgreSQL como base de datos y Liquibase como dueño del esquema.

## Stack

| Componente | Versión / tecnología |
|---|---|
| Java | 25 |
| Spring Boot | 4.2.0 (Web MVC, Data JPA, Validation) |
| Base de datos | PostgreSQL 16 |
| Migraciones | Liquibase |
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
  `ICategoriaRepositoryPort`, `IMarcaRepositoryPort`, `IProveedorRepositoryPort` e
  `IMovimientoStockRepositoryPort`.
- Los adaptadores de `infrastructure` implementan esos puertos con Spring Data JPA.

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

3. La API queda disponible en `http://localhost:8080` y la documentación OpenAPI en
   `http://localhost:8080/swagger-ui.html`.

### Configuración

La conexión se define en `src/main/resources/application.yaml` y puede sobreescribirse con
variables de entorno:

| Variable | Valor por defecto |
|---|---|
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `postgres` |

- `spring.jpa.hibernate.ddl-auto=validate`: Hibernate solo valida el esquema, no lo modifica.
- Los cambios de esquema se agregan como changesets de Liquibase en
  `src/main/resources/db/changelog/`.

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

### Verificación

```bash
docker exec pos-postgres psql -U postgres -d pos_db -c \
  "SELECT COUNT(*) AS categorias FROM categorias; \
   SELECT COUNT(*) AS marcas FROM marcas; \
   SELECT COUNT(*) AS proveedores FROM proveedores; \
   SELECT COUNT(*) AS productos FROM productos;"
```

## Endpoints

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
- `usuario_id` y `venta_id` se almacenan como columnas nullable; sus claves foráneas se
  agregarán cuando existan las tablas `usuarios` y `ventas`.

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
| `400` | Validación del DTO, tipo de movimiento inválido, stock insuficiente u otra regla de negocio (`IllegalArgumentException`) |
| `404` | Producto, categoría, marca, proveedor o movimiento inexistente |
| `409` | SKU, código de barras, nombre de catálogo o documento fiscal duplicado, o conflicto de integridad en base de datos |
| `500` | Error no controlado |

La documentación interactiva de OpenAPI está disponible en `/swagger-ui.html` y el documento
JSON en `/v3/api-docs`.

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
- `MovimientoStockUseCaseTest`: entradas, salidas, ajustes, stock insuficiente, producto
  inexistente y validación de tipos con Mockito.
- `ApiApplicationTests`: verificación de arranque del contexto.

## Convenciones

- Claves primarias UUID.
- Borrado lógico con `estaActivo=false`; no se eliminan filas.
- Auditoría automática con `fecha_alta` y `ultima_actualizacion` (`@PrePersist` / `@PreUpdate`).
- El esquema se versiona únicamente con Liquibase; no se modifican tablas a mano en producción.
