# API POS

API REST para la gestión de productos de un punto de venta (POS). Implementa el CRUD de
productos, listado paginado con búsqueda parcial y búsquedas exactas por SKU, código de barras
y nombre, con PostgreSQL como base de datos y Liquibase como dueño del esquema.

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
- Los casos de uso dependen del puerto `IProductoDomainRepositoryPort`.
- `ProductoRepositoryAdapter` implementa el puerto con Spring Data JPA.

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

Base: `/api/productos`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/productos` | Crear producto | `201`, `400`, `404`, `409` |
| `GET` | `/api/productos?q=&page=0&size=20` | Listar productos de forma paginada con búsqueda parcial | `200` |
| `GET` | `/api/productos/{productoId}` | Buscar por id | `200`, `404` |
| `GET` | `/api/productos/sku/{sku}` | Buscar por SKU | `200`, `404` |
| `GET` | `/api/productos/codigo-barras/{codigoBarras}` | Buscar por código de barras | `200`, `404` |
| `GET` | `/api/productos/nombre/{nombre}` | Buscar por nombre exacto | `200`, `404` |
| `PUT` | `/api/productos/{productoId}` | Actualizar producto, incluidos sus flags de estado | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/productos/{productoId}` | Borrado lógico | `204`, `404` |

- `q` busca de forma parcial e insensible a mayúsculas en nombre, SKU y código de barras.
- `size` se limita a `100`; `page` comienza en `0`.
- Al crear, el producto siempre queda con `mostrarEnPos=true` y `estaActivo=true`; el DTO de
  creación no acepta esos campos.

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
| `400` | Validación del DTO o regla de negocio (`IllegalArgumentException`) |
| `404` | Producto, categoría, marca o proveedor inexistente |
| `409` | SKU o código de barras duplicado, o conflicto de integridad en base de datos |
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
  `descontarStock`) sin Spring ni base de datos.
- `ApiApplicationTests`: verificación de arranque del contexto.

## Convenciones

- Claves primarias UUID.
- Borrado lógico con `estaActivo=false`; no se eliminan filas.
- Auditoría automática con `fecha_alta` y `ultima_actualizacion` (`@PrePersist` / `@PreUpdate`).
- El esquema se versiona únicamente con Liquibase; no se modifican tablas a mano en producción.
