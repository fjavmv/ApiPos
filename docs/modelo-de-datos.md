# Modelo de datos — API POS

Guía práctica del esquema que usa la API. Está pensada para que cualquier persona del
equipo pueda entender **qué guarda cada tabla, por qué existe y cómo se relaciona**, sin
tener que leer todo el código.

> **Motor:** PostgreSQL 16 · **Base:** `pos_db` · **Migraciones:** Liquibase
> **Estado:** MVP `v1.0.3-mvp` (API `1.0.2`) + cambio de efectivo · **Tablas de negocio:** 13 · **Changesets:** 9

Documento relacionado: [`README.md`](../README.md).

---

## Índice

1. [Cómo leer este documento](#1-cómo-leer-este-documento)
2. [Resumen del modelo](#2-resumen-del-modelo)
3. [Convenciones generales](#3-convenciones-generales)
4. [Diagrama de relaciones](#4-diagrama-de-relaciones)
5. [Diccionario de tablas](#5-diccionario-de-tablas)
6. [Relaciones y cardinalidades](#6-relaciones-y-cardinalidades)
7. [Flujo de datos de una venta](#7-flujo-de-datos-de-una-venta)
8. [Migraciones de Liquibase](#8-migraciones-de-liquibase)
9. [Datos precargados](#9-datos-precargados)
10. [Consultas útiles](#10-consultas-útiles)
11. [Cómo cambiar el esquema](#11-cómo-cambiar-el-esquema)
12. [Errores comunes](#12-errores-comunes)
13. [Glosario](#13-glosario)

---

## 1. Cómo leer este documento

Cada tabla tiene:

- **Para qué sirve:** explicación en lenguaje simple.
- **Columnas:** nombre, tipo, si acepta `NULL`, valor por defecto, restricciones y qué significa.
- **Índices y restricciones:** lo que la base hace cumplir.
- **Reglas de negocio:** lo que la aplicación valida además de la base.

Si eres nuevo en el proyecto, empieza por el [resumen](#2-resumen-del-modelo) y el
[diagrama](#4-diagrama-de-relaciones). Luego baja a la tabla que necesites.

---

## 2. Resumen del modelo

El POS se divide en cinco módulos:

| Módulo | Tablas | Para qué |
|---|---|---|
| Catálogo e inventario | `categorias`, `marcas`, `proveedores`, `productos`, `movimientos_stock` | Qué se vende y cuánto queda |
| Seguridad | `roles`, `usuarios` | Quién puede entrar y qué puede hacer |
| Clientes | `clientes` | A quién se le vende |
| Caja | `turnos_caja` | Apertura, cierre y arqueo del efectivo |
| Ventas | `metodos_pago`, `ventas`, `detalle_ventas`, `pagos` | Tickets, líneas y formas de pago |

Regla mental rápida:

```
Producto  → pertenece a una Categoría, opcionalmente a Marca y Proveedor
Venta     → la hace un Usuario, en un Turno, opcionalmente a un Cliente
Venta     → tiene muchas líneas (Detalle_Ventas) y muchos Pagos
Venta     → genera Movimientos_Stock de tipo SALIDA
```

---

## 3. Convenciones generales

| Convención | Detalle |
|---|---|
| Clave primaria | `UUID` con nombre `<entidad>_id` (ej. `producto_id`) |
| Generación de UUID | La aplicación, con Hibernate `GenerationType.UUID`. La base **no** tiene `DEFAULT gen_random_uuid()` |
| Auditoría | `fecha_alta` y `ultima_actualizacion` en todas las tablas |
| Fechas | `timestamp without time zone`; la aplicación usa `LocalDateTime` |
| Dinero | `numeric(10,2)` — nunca `float`/`double` |
| Porcentajes | `numeric(5,2)` o `numeric(3,2)` según la columna |
| Borrado lógico | `esta_activo = false` en catálogos, clientes, roles, usuarios y métodos de pago |
| Historial | Ventas, detalles, pagos y movimientos **no se borran** |
| Nombres | Tablas en plural, columnas en `snake_case` |
| Zona horaria | El servidor y PostgreSQL deben compartir zona horaria |

> Además de las 13 tablas de negocio, Liquibase crea sus propias tablas de control:
> `databasechangelog` y `databasechangeloglock`. No las edites a mano.

### ¿Qué tablas tienen `esta_activo`?

| Con `esta_activo` | Sin `esta_activo` |
|---|---|
| `categorias`, `marcas`, `proveedores`, `productos`, `clientes`, `roles`, `usuarios`, `metodos_pago` | `movimientos_stock`, `turnos_caja`, `ventas`, `detalle_ventas`, `pagos` |

Las tablas sin `esta_activo` son históricas o transaccionales. La anulación de una venta no
borra nada: cambia `ventas.estado` a `Anulada`, repone stock y registra una `ENTRADA` en el
Kardex mediante un caso de uso transaccional.

---

## 4. Diagrama de relaciones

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

Lectura: `A ||--o{ B` significa “un A tiene muchos B”. Por ejemplo, una categoría tiene
muchos productos y un producto pertenece a una categoría.

---

## 5. Diccionario de tablas

### 5.1 Módulo Catálogo e Inventario

#### `categorias`

Agrupa productos para organizar el catálogo y la pantalla de ventas.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `categoria_id` | `uuid` | No | — | PK | Identificador único |
| `nombre` | `varchar(100)` | No | — | UNIQUE | Nombre de la categoría (ej. “Bebidas”) |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** `categorias_pkey` (PK), `categorias_nombre_key` (UNIQUE).

**Reglas:** el nombre se normaliza (trim) y no puede repetirse; eliminar es lógico.

#### `marcas`

Fabricantes de los productos.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `marca_id` | `uuid` | No | — | PK | Identificador único |
| `nombre` | `varchar(100)` | No | — | UNIQUE | Nombre de la marca |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** `marcas_pkey` (PK), `marcas_nombre_key` (UNIQUE).

#### `proveedores`

Empresas o distribuidores que abastecen el inventario.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `proveedor_id` | `uuid` | No | — | PK | Identificador único |
| `nombre` | `varchar(150)` | No | — | — | Razón social o nombre comercial |
| `documento_fiscal` | `varchar(50)` | Sí | — | UNIQUE | CUIT, RUC, RFC, NIF |
| `direccion` | `varchar(255)` | Sí | — | — | Dirección física |
| `telefono` | `varchar(30)` | Sí | — | — | Teléfono de contacto |
| `email` | `varchar(150)` | Sí | — | — | Correo para pedidos |
| `contacto` | `varchar(150)` | Sí | — | — | Persona de contacto |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** `proveedores_pkey` (PK), `uq_proveedores_documento_fiscal` (UNIQUE).

> `documento_fiscal` es único pero **nullable**: PostgreSQL permite varios `NULL`, así que
> puede haber varios proveedores sin documento. Si se informa, no puede repetirse.

#### `productos`

El núcleo del inventario. Guarda datos comerciales y el stock actual.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `producto_id` | `uuid` | No | — | PK | Identificador único |
| `sku` | `varchar(50)` | No | — | UNIQUE | Código interno de la tienda |
| `codigo_barras` | `varchar(50)` | Sí | — | UNIQUE | Código EAN/ISBN |
| `nombre` | `varchar(150)` | No | — | — | Nombre comercial |
| `descripcion` | `text` | Sí | — | — | Detalle libre |
| `categoria_id` | `uuid` | No | — | FK → `categorias` | Categoría |
| `marca_id` | `uuid` | Sí | — | FK → `marcas` | Marca |
| `proveedor_id` | `uuid` | Sí | — | FK → `proveedores` | Proveedor principal |
| `presentacion` | `varchar(255)` | Sí | — | — | Ej. “Botella 500 ml” |
| `precio_compra` | `numeric(10,2)` | No | — | — | Costo |
| `precio_venta` | `numeric(10,2)` | No | — | — | Precio de venta **sin impuesto** |
| `tasa_impuesto` | `numeric(5,2)` | No | — | — | Porcentaje de impuesto (ej. `21.00`) |
| `stock_actual` | `integer` | No | `0` | — | Unidades disponibles |
| `stock_minimo` | `integer` | No | `0` | — | Umbral de reposición |
| `descuento_porcentaje` | `numeric(5,2)` | Sí | `0` | — | Descuento fijo del producto |
| `mostrar_en_pos` | `boolean` | No | `true` | — | Visible en la pantalla de ventas |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `productos_sku_key` (UNIQUE), `productos_codigo_barras_key` (UNIQUE),
`idx_productos_nombre`, `idx_productos_categoria`, `idx_productos_marca`,
`idx_productos_proveedor`.

**Reglas:**
- `precio_compra` y `precio_venta` deben ser mayores a `0` (validación de API).
- `tasa_impuesto` y `descuento_porcentaje` van de `0` a `100`.
- El stock se modifica **solo** por movimientos de Kardex o por una venta.
- `necesitaReposicion()` es verdadero cuando `stock_actual <= stock_minimo`.

#### `movimientos_stock` (Kardex)

Historial inmutable de entradas, salidas y ajustes de inventario.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `movimiento_id` | `uuid` | No | — | PK | Identificador único |
| `producto_id` | `uuid` | No | — | FK → `productos` | Producto afectado |
| `usuario_id` | `uuid` | Sí | — | FK → `usuarios` | Quién hizo el movimiento |
| `tipo` | `varchar(20)` | No | — | — | `ENTRADA`, `SALIDA` o `AJUSTE` |
| `cantidad` | `integer` | No | — | — | Unidades del movimiento |
| `motivo` | `varchar(255)` | No | — | — | Ej. “Compra proveedor” o “Venta TICK-000001” |
| `venta_id` | `uuid` | Sí | — | FK → `ventas` | Venta que lo originó, si aplica |
| `fecha_alta` | `timestamp` | No | — | — | Cuándo ocurrió |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `idx_movimientos_stock_producto`, `idx_movimientos_stock_fecha`,
`idx_movimientos_stock_venta`.

**Reglas:**
- `ENTRADA` suma stock.
- `SALIDA` resta stock; falla si no alcanza.
- `AJUSTE` fija el stock exactamente en `cantidad` (puede ser `0`).
- No hay `PUT` ni `DELETE`: el Kardex es inmutable.
- `tipo` y `cantidad` **no** tienen `CHECK` en la base; los valida la aplicación. Si se
  necesita una regla a nivel de base, se agrega con un changeset nuevo.

---

### 5.2 Módulo Seguridad

#### `roles`

Define los permisos disponibles.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `rol_id` | `uuid` | No | — | PK | Identificador único |
| `nombre` | `varchar(50)` | No | — | UNIQUE | Ej. `Administrador`, `Cajero` |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `roles_nombre_key` (UNIQUE).

**Roles base:** `Administrador` y `Cajero` se crean al arrancar si no existen.

#### `usuarios`

Personal que opera el POS.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `usuario_id` | `uuid` | No | — | PK | Identificador único |
| `nombre` | `varchar(100)` | No | — | — | Nombre completo |
| `email` | `varchar(100)` | No | — | UNIQUE | Usuario para login |
| `password_hash` | `varchar(255)` | No | — | — | Hash BCrypt |
| `pin` | `varchar(10)` | Sí | — | — | Reservado; no se usa en la API |
| `rol_id` | `uuid` | Sí | — | FK → `roles` | Rol asignado |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico / bloqueo |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `usuarios_email_key` (UNIQUE), `idx_usuarios_rol`.

**Reglas:**
- El email se guarda en minúsculas y no puede repetirse.
- La contraseña nunca se guarda en texto plano: se hashea con BCrypt.
- La API exige rol al crear/actualizar, aunque la columna permita `NULL`.
- Un usuario inactivo no puede autenticarse.

---

### 5.3 Módulo Clientes

#### `clientes`

Personas o empresas a las que se les vende.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `cliente_id` | `uuid` | No | — | PK | Identificador único |
| `documento` | `varchar(50)` | No | — | UNIQUE | DNI, CUIT, RUC, etc. |
| `nombre` | `varchar(150)` | No | — | — | Nombre o razón social |
| `direccion` | `varchar(255)` | Sí | — | — | Dirección |
| `telefono` | `varchar(50)` | Sí | — | — | Teléfono |
| `email` | `varchar(100)` | Sí | — | — | Correo para tickets |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `clientes_documento_key` (UNIQUE), `idx_clientes_nombre`.

**Reglas:**
- `documento` se normaliza a mayúsculas y es único.
- `email` se normaliza a minúsculas.
- Los campos vacíos se guardan como `NULL`.
- Una venta sin cliente se considera **Consumidor Final**.

---

### 5.4 Módulo Caja

#### `turnos_caja`

Cada apertura y cierre de caja.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `turno_caja_id` | `uuid` | No | — | PK | Identificador único |
| `usuario_apertura_id` | `uuid` | No | — | FK → `usuarios` | Quién abrió |
| `fecha_apertura` | `timestamp` | No | — | — | Inicio del turno |
| `monto_inicial` | `numeric(10,2)` | No | — | `>= 0` | Fondo inicial |
| `fecha_cierre` | `timestamp` | Sí | — | — | Fin del turno |
| `monto_final_sistema` | `numeric(10,2)` | Sí | — | `>= 0` | Esperado por el sistema |
| `monto_final_real` | `numeric(10,2)` | Sí | — | `>= 0` | Contado físicamente |
| `diferencia` | `numeric(10,2)` | Sí | — | — | `monto_final_real - monto_final_sistema` |
| `estado` | `varchar(20)` | No | — | CHECK | `Abierto` o `Cerrado` |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `idx_turnos_caja_usuario`, `idx_turnos_caja_estado`,
`idx_turnos_caja_fecha_apertura`.

**Restricciones especiales:**
- `ck_turnos_caja_estado`: `estado IN ('Abierto', 'Cerrado')`.
- `ck_turnos_caja_montos`: montos no negativos.
- `idx_turnos_caja_abierto`: índice **único parcial** sobre `estado` cuando
  `estado = 'Abierto'`. Esto garantiza a nivel de base que exista **un solo turno abierto**.

**Cálculo del cierre:**
```
monto_final_sistema = monto_inicial + Σ pagos en efectivo del turno
diferencia          = monto_final_real - monto_final_sistema
```

`monto_final_sistema`, `monto_final_real` y `diferencia` son `NULL` mientras el turno está
abierto.

---

### 5.5 Módulo Ventas

#### `metodos_pago`

Catálogo de formas de pago.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `metodo_pago_id` | `uuid` | No | — | PK | Identificador único |
| `nombre` | `varchar(50)` | No | — | UNIQUE | Ej. `Efectivo`, `Tarjeta` |
| `esta_activo` | `boolean` | No | `true` | — | Borrado lógico |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `metodos_pago_nombre_key` (UNIQUE).

**Datos precargados:** `Efectivo`, `Tarjeta`, `Transferencia` (ver [sección 9](#9-datos-precargados)).

#### `ventas`

Cabecera del ticket.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `venta_id` | `uuid` | No | — | PK | Identificador único |
| `numero_ticket` | `varchar(50)` | No | — | UNIQUE | Ej. `TICK-000001` |
| `cliente_id` | `uuid` | Sí | — | FK → `clientes` | `NULL` = Consumidor Final |
| `usuario_id` | `uuid` | No | — | FK → `usuarios` | Cajero |
| `turno_caja_id` | `uuid` | No | — | FK → `turnos_caja` | Turno en que se vendió |
| `fecha_venta` | `timestamp` | No | — | — | Momento de la venta |
| `subtotal` | `numeric(10,2)` | No | — | `>= 0` | Suma de bases antes de descuento |
| `total_impuestos` | `numeric(10,2)` | No | — | `>= 0` | Suma de impuestos |
| `total_descuentos` | `numeric(10,2)` | No | — | `>= 0` | Suma de descuentos |
| `total` | `numeric(10,2)` | No | — | `>= 0` | Total final |
| `estado` | `varchar(20)` | No | — | CHECK | `Completada`, `Anulada` o `Pendiente` |
| `fecha_anulacion` | `timestamp` | Sí | — | — | Cuándo se anuló |
| `usuario_anulacion_id` | `uuid` | Sí | — | FK → `usuarios` | Administrador que anuló |
| `motivo_anulacion` | `varchar(255)` | Sí | — | — | Motivo de la anulación |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `ventas_numero_ticket_key` (UNIQUE), `idx_ventas_fecha`,
`idx_ventas_cliente`, `idx_ventas_turno`, `idx_ventas_estado`,
`idx_ventas_usuario_anulacion`.

**Restricciones:**
- `ck_ventas_estado`: estados permitidos.
- `ck_ventas_montos`: montos no negativos.
- `ck_ventas_anulacion`: si `estado = 'Anulada'`, exige `fecha_anulacion`,
  `usuario_anulacion_id` y `motivo_anulacion` no nulos.

**Numeración:** `numero_ticket` se genera con la secuencia `venta_ticket_seq` y el formato
`TICK-%06d`. La secuencia evita colisiones concurrentes.

**Importante:** el nombre y el documento del cliente **no** se guardan en `ventas`; se leen
del cliente actual al consultar la venta. Si el cliente cambia de nombre, el ticket mostrará
el nombre nuevo. Solo se congela el `cliente_id`.

**Anulación:** solo un `Administrador` puede anular una venta y únicamente si el turno sigue
abierto. La venta no se borra: se marca `Anulada` y se guardan `fecha_anulacion`,
`usuario_anulacion_id` y `motivo_anulacion`. El stock se repone y se registra una `ENTRADA`
en `movimientos_stock`.

#### `detalle_ventas`

Líneas del ticket.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `detalle_venta_id` | `uuid` | No | — | PK | Identificador único |
| `venta_id` | `uuid` | No | — | FK → `ventas` | Ticket |
| `producto_id` | `uuid` | No | — | FK → `productos` | Producto vendido |
| `cantidad` | `integer` | No | — | `> 0` | Unidades |
| `precio_unitario` | `numeric(10,2)` | No | — | `>= 0` | Precio **al momento** de la venta |
| `descuento_item` | `numeric(10,2)` | No | `0` | `>= 0` | Descuento de la línea |
| `subtotal` | `numeric(10,2)` | No | — | `>= 0` | Neto de descuento, **sin** impuesto |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `idx_detalle_ventas_venta`, `idx_detalle_ventas_producto`.
**Restricciones:** `ck_detalle_ventas_cantidad` y `ck_detalle_ventas_montos`.

**Importante:** se congelan `precio_unitario`, `descuento_item` y `subtotal`. El nombre y
el SKU **no** se guardan en esta tabla: al consultar la venta se leen del producto actual.
Si el producto cambia de nombre, el ticket mostrará el nombre nuevo.

#### `pagos`

Desglose de cómo se pagó el ticket. Permite pagos mixtos.

| Campo | Tipo | Nulo | Default | Restricciones | Descripción |
|---|---|---|---|---|---|
| `pago_id` | `uuid` | No | — | PK | Identificador único |
| `venta_id` | `uuid` | No | — | FK → `ventas` | Ticket |
| `metodo_pago_id` | `uuid` | No | — | FK → `metodos_pago` | Forma de pago |
| `monto` | `numeric(10,2)` | No | — | `> 0` | Importe aplicado a la venta |
| `monto_recibido` | `numeric(10,2)` | Sí | — | `>= monto` si no es nulo | Efectivo entregado por el cliente |
| `cambio_entregado` | `numeric(10,2)` | No | `0` | `>= 0` | Vuelto calculado por el backend |
| `referencia` | `varchar(100)` | Sí | — | — | Nro. de operación, etc. |
| `fecha_alta` | `timestamp` | No | — | — | Fecha de creación |
| `ultima_actualizacion` | `timestamp` | No | — | — | Última modificación |

**Índices:** PK, `idx_pagos_venta`, `idx_pagos_metodo`.
**Restricciones:**
- `ck_pagos_monto` (`monto > 0`).
- `ck_pagos_cambio`:
  - si `monto_recibido IS NULL` → `cambio_entregado = 0`;
  - si `monto_recibido IS NOT NULL` → `monto_recibido >= monto` y
    `cambio_entregado = monto_recibido - monto`.

**Reglas:**
- La suma de `monto` debe ser **exactamente** `ventas.total`. Se valida en la aplicación
  antes de guardar.
- Solo el efectivo usa `monto_recibido`; tarjeta y transferencia lo dejan en `NULL`.
- `cambio_entregado` **nunca** lo envía el cliente: lo calcula
  `Pago.registrarPagoEfectivo(...)`.
- Si en efectivo se omite `monto_recibido`, se asume pago exacto y el cambio es `0`.
- El cierre de caja suma `monto`, no `monto_recibido`: el cambio entregado no es una venta
  adicional ni un egreso del turno.

---

## 6. Relaciones y cardinalidades

| Relación | Cardinalidad | Columna |
|---|---|---|
| Categoría → Productos | 1 : N | `productos.categoria_id` |
| Marca → Productos | 1 : N | `productos.marca_id` |
| Proveedor → Productos | 1 : N | `productos.proveedor_id` |
| Producto → Movimientos | 1 : N | `movimientos_stock.producto_id` |
| Usuario → Movimientos | 1 : N | `movimientos_stock.usuario_id` |
| Venta → Movimientos | 1 : N | `movimientos_stock.venta_id` |
| Rol → Usuarios | 1 : N | `usuarios.rol_id` |
| Usuario → Turnos | 1 : N | `turnos_caja.usuario_apertura_id` |
| Usuario → Ventas | 1 : N | `ventas.usuario_id` |
| Cliente → Ventas | 1 : N | `ventas.cliente_id` |
| Turno → Ventas | 1 : N | `ventas.turno_caja_id` |
| Venta → Detalles | 1 : N | `detalle_ventas.venta_id` |
| Venta → Pagos | 1 : N | `pagos.venta_id` |
| Método de pago → Pagos | 1 : N | `pagos.metodo_pago_id` |

---

## 7. Flujo de datos de una venta

Cuando se registra una venta, la aplicación hace lo siguiente dentro de **una sola
transacción**:

1. Valida usuario, turno abierto y cliente (si se envió).
2. Bloquea cada producto con `SELECT ... FOR UPDATE` para evitar carreras.
3. Calcula por línea:
   ```
   base       = precio_venta × cantidad
   descuento  = base × descuento_porcentaje / 100
   subtotal   = base − descuento
   impuesto   = subtotal × tasa_impuesto / 100
   ```
4. Suma totales y valida que `Σ pagos.monto` coincida con el total.
5. Inserta `ventas`.
6. Inserta `detalle_ventas`.
7. Inserta `pagos`, incluyendo `monto_recibido` y `cambio_entregado` cuando es efectivo.
8. Actualiza `productos.stock_actual`.
9. Inserta un `movimientos_stock` de tipo `SALIDA` por cada producto.
10. Si algo falla, hace **rollback** completo.

Consulta para ver una venta completa:

```sql
SELECT v.numero_ticket,
       v.fecha_venta,
       v.total,
       p.nombre AS producto,
       d.cantidad,
       d.precio_unitario,
       d.descuento_item,
       d.subtotal
FROM ventas v
JOIN detalle_ventas d ON d.venta_id = v.venta_id
JOIN productos p      ON p.producto_id = d.producto_id
WHERE v.numero_ticket = 'TICK-000001';
```

### 7.1 Cálculo del cambio de efectivo

El cambio se calcula antes de persistir la venta, en el modelo de dominio:

```text
monto_recibido   = efectivo entregado (opcional; si falta, se usa monto)
cambio_entregado = monto_recibido - monto
```

| Caso | `monto_recibido` | `cambio_entregado` |
|---|---|---|
| Efectivo, pago exacto | `monto` | `0.00` |
| Efectivo, recibido mayor | valor informado | diferencia |
| Efectivo, recibido menor | — | error `400`, no se guarda |
| Tarjeta/transferencia | `NULL` | `0.00` |

Reglas de integridad:

- `ck_pagos_cambio` impide cambios negativos o inconsistentes.
- El cliente no puede enviar `cambio_entregado`; el DTO solo acepta `montoRecibido`.
- El efectivo esperado del turno se calcula con `monto`, no con `monto_recibido`.

### 7.2 Anulación de una venta

La anulación también es transaccional:

1. Bloquea la venta con `SELECT ... FOR UPDATE`.
2. Valida que el usuario sea `Administrador`.
3. Valida que el turno de la venta siga en estado `Abierto`.
4. Valida que la venta esté `Completada` y que tenga motivo.
5. Marca la venta como `Anulada` y guarda fecha, usuario y motivo.
6. Bloquea cada producto vendido y le repone la cantidad.
7. Inserta un movimiento `ENTRADA` en el Kardex con motivo `Anulación TICK-XXXXXX`.
8. Si algo falla, hace **rollback** completo.

Los pagos y el detalle originales se conservan. Los reportes y el cierre de caja excluyen
las ventas `Anulada` porque solo suman `Completada`.

---

## 8. Migraciones de Liquibase

El esquema se crea desde cero al arrancar la aplicación. Los changesets viven en
`src/main/resources/db/changelog/` y se incluyen en `db.changelog-master.yaml`.

| Changeset | Qué crea |
|---|---|
| `001-create-initial-schema` | `categorias`, `marcas`, `proveedores`, `productos` y sus FKs |
| `002-align-schema` | Defaults de `esta_activo`, `stock_*`, `mostrar_en_pos`; unique de documento fiscal; índices de productos |
| `003-create-movimientos-stock` | `movimientos_stock`, FK a productos e índices |
| `004-create-roles-usuarios` | `roles`, `usuarios`, FK de rol y FK de `movimientos_stock.usuario_id` |
| `005-create-clientes` | `clientes` e índice por nombre |
| `006-create-turnos-caja` | `turnos_caja`, FKs, checks, índices y unique parcial de turno abierto |
| `007-create-ventas` | Secuencia de tickets, `metodos_pago`, `ventas`, `detalle_ventas`, `pagos`, FKs, índices, checks y métodos de pago iniciales |
| `008-anulacion-ventas` | Columnas de auditoría de anulación en `ventas`, FK a usuarios, índice y check |
| `009-cambio-efectivo` | Columnas `pagos.monto_recibido` y `pagos.cambio_entregado`, default `0` y check `ck_pagos_cambio` |

**Nunca edites un changeset ya aplicado.** Liquibase guarda checksums y fallará al
arrancar. Para cambiar algo, crea un changeset nuevo (`010-...`).

---

## 9. Datos precargados

### Roles

| Rol | Cuándo se crea |
|---|---|
| `Administrador` | Al primer arranque, si no existe |
| `Cajero` | Al primer arranque, si no existe |

### Usuario administrador

Se crea si el email configurado no existe:

| Variable | Default |
|---|---|
| `ADMIN_NOMBRE` | `Administrador` |
| `ADMIN_EMAIL` | `admin@pos.local` |
| `ADMIN_PASSWORD` | `admin123` |

La contraseña se guarda hasheada con BCrypt. Si el usuario ya existe, **no** se actualiza.

### Métodos de pago

| UUID | Nombre |
|---|---|
| `44444444-4444-4444-4444-444444444441` | `Efectivo` |
| `44444444-4444-4444-4444-444444444442` | `Tarjeta` |
| `44444444-4444-4444-4444-444444444443` | `Transferencia` |

### Datos de ejemplo (scripts)

`scripts/seed-datos-prueba.sql` crea categoría, marca, proveedor y 10 productos. Los UUIDs
de catálogo son:

| Entidad | UUID |
|---|---|
| Categoría `Bebidas` | `11111111-1111-1111-1111-111111111111` |
| Marca `Marca Demo` | `22222222-2222-2222-2222-222222222222` |
| Proveedor `Proveedor Demo` | `33333333-3333-3333-3333-333333333333` |

---

## 10. Consultas útiles

### Productos con stock bajo

```sql
SELECT sku, nombre, stock_actual, stock_minimo,
       (stock_minimo - stock_actual) AS faltante
FROM productos
WHERE esta_activo = TRUE
  AND stock_actual <= stock_minimo
ORDER BY stock_actual ASC, nombre ASC;
```

### Ventas del día

```sql
SELECT numero_ticket, fecha_venta, total
FROM ventas
WHERE estado = 'Completada'
  AND fecha_venta >= CURRENT_DATE
  AND fecha_venta < CURRENT_DATE + INTERVAL '1 day'
ORDER BY fecha_venta DESC;
```

### Efectivo esperado de un turno

```sql
SELECT t.turno_caja_id,
       t.monto_inicial,
       COALESCE(SUM(CASE WHEN LOWER(m.nombre) = 'efectivo' THEN p.monto ELSE 0 END), 0) AS efectivo,
       t.monto_inicial
         + COALESCE(SUM(CASE WHEN LOWER(m.nombre) = 'efectivo' THEN p.monto ELSE 0 END), 0) AS esperado
FROM turnos_caja t
LEFT JOIN ventas v       ON v.turno_caja_id = t.turno_caja_id
                        AND v.estado = 'Completada'
LEFT JOIN pagos p        ON p.venta_id = v.venta_id
LEFT JOIN metodos_pago m ON m.metodo_pago_id = p.metodo_pago_id
WHERE t.turno_caja_id = '<UUID>'
GROUP BY t.turno_caja_id, t.monto_inicial;
```

> La consulta suma `p.monto` (importe aplicado), no `p.monto_recibido`. El cambio entregado
> ya está descontado del efectivo real y no debe sumarse dos veces.

### Kardex de un producto

```sql
SELECT fecha_alta, tipo, cantidad, motivo, venta_id
FROM movimientos_stock
WHERE producto_id = '<UUID>'
ORDER BY fecha_alta DESC;
```

### Ventas anuladas

```sql
SELECT v.numero_ticket,
       v.fecha_venta,
       v.total,
       v.fecha_anulacion,
       u.nombre AS anulada_por,
       v.motivo_anulacion
FROM ventas v
JOIN usuarios u ON u.usuario_id = v.usuario_anulacion_id
WHERE v.estado = 'Anulada'
ORDER BY v.fecha_anulacion DESC;
```

### Ventas por cliente

```sql
SELECT c.documento, c.nombre, COUNT(*) AS compras, SUM(v.total) AS total
FROM ventas v
JOIN clientes c ON c.cliente_id = v.cliente_id
WHERE v.estado = 'Completada'
GROUP BY c.documento, c.nombre
ORDER BY total DESC;
```

### Verificar que no haya dos turnos abiertos

```sql
SELECT estado, COUNT(*)
FROM turnos_caja
WHERE estado = 'Abierto'
GROUP BY estado;  -- debe devolver 0 o 1 fila con count = 1
```

---

## 11. Cómo cambiar el esquema

1. Crea un archivo nuevo en `src/main/resources/db/changelog/`, por ejemplo
   `010-agregar-campo.yaml`.
2. Usa un `id` nuevo y único.
3. Agrega el `include` al final de `db.changelog-master.yaml`.
4. Arranca la aplicación: Liquibase aplica el cambio.
5. Actualiza las entidades JPA y los mappers si corresponde.
6. Actualiza este documento y el README.

Ejemplo:

```yaml
databaseChangeLog:
  - changeSet:
      id: 010-agregar-campo-ejemplo
      author: javier
      changes:
        - addColumn:
            tableName: productos
            columns:
              - column:
                  name: ejemplo
                  type: varchar(50)
```

> Si necesitas revertir, escribe un changeset nuevo que deshaga el cambio. No borres ni
> edites el changeset original.

---

## 12. Errores comunes

| Error | Causa | Solución |
|---|---|---|
| `invalid input syntax for type uuid` | Se envió un texto que no es UUID | Usa un UUID válido |
| `duplicate key value violates unique constraint` | SKU, email, documento o nombre repetido | Revisa el valor; la API suele responder `409` |
| `insert or update violates foreign key constraint` | Referencia a un id inexistente | Verifica que la categoría/producto/cliente exista |
| `new row violates check constraint` | Estado o monto inválido | Usa los valores permitidos y montos no negativos |
| `could not serialize access` | Dos transacciones compiten por el mismo producto | Reintenta la operación |
| `Schema-validation: missing table` | Liquibase no se aplicó o apunta a otra base | Revisa `DB_URL` y los logs de arranque |
| `Liquibase checksum validation failed` | Se editó un changeset ya aplicado | Crea uno nuevo; no edites los aplicados |

---

## 13. Glosario

| Término | Significado |
|---|---|
| **Kardex** | Historial de movimientos de inventario |
| **SKU** | Código interno único de producto |
| **Turno** | Período entre apertura y cierre de caja |
| **Arqueo** | Comparación entre efectivo contado y esperado |
| **Consumidor Final** | Venta sin cliente identificado (`cliente_id = NULL`) |
| **Ticket** | Comprobante de venta (`TICK-000001`) |
| **Changeset** | Unidad de migración de Liquibase |
| **UUID** | Identificador único de 128 bits |
| **FK** | Foreign key / clave foránea |
| **PK** | Primary key / clave primaria |
| **Check** | Restricción que valida una condición en la base |
| **Borrado lógico** | Marcar `esta_activo = false` en lugar de borrar |
| **Anulación** | Pasar una venta a `Anulada`, reponer stock y registrar la auditoría |
