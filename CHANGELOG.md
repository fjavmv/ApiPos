# Changelog — API POS

Cambios relevantes por versión y tag. El proyecto usa tags `v1.0.x-mvp` sobre `main` y
desarrolla en `Develop`.

> **Estado actual:** `v1.0.3-mvp` (documentación) · **API:** `1.0.2`
> **Esquema:** 13 tablas de negocio · **Migraciones:** 9 · **Pruebas:** 116

---

## [No publicado] — Cambio de efectivo

### Añadido

- Cobro con cambio (vuelto) para pagos en efectivo:
  - `montoRecibido` opcional en el request de venta;
  - `cambioEntregado` calculado en el backend;
  - `montoRecibido` y `cambioEntregado` en la respuesta de cada pago.
- Migración `009-cambio-efectivo`:
  - `pagos.monto_recibido` (`numeric(10,2)`, nullable);
  - `pagos.cambio_entregado` (`numeric(10,2)`, default `0`, not null);
  - check `ck_pagos_cambio` para cambios no negativos y consistentes.
- `Pago.registrarPagoEfectivo(...)` y `Pago.registrarPagoSinCambio(...)`.
- Pruebas `PagoTest` y casos de cambio en `VentaUseCaseTest`.
- Documentación de flujos, relaciones entre clases, guía de modificación y detalle de las
  9 migraciones en `README.md` y `docs/modelo-de-datos.md`.

### Reglas

- En efectivo: `cambioEntregado = montoRecibido − monto`.
- Si falta `montoRecibido` en efectivo, se asume pago exacto y el cambio es `0`.
- Efectivo insuficiente → `400`.
- Tarjeta/transferencia no generan cambio; si envían `montoRecibido`, debe coincidir con
  `monto` y se guarda como `NULL`.
- La suma de pagos y el cierre de caja siguen usando `monto`, no `montoRecibido`.

### Notas

- No se implementaron devoluciones de mercancía ni notas de crédito.
- Pruebas: **116**.
- Esquema: **9 migraciones**.

---

## [No publicado] — Análisis de estado y roadmap

- Nuevo `docs/estado-y-pendientes.md` con el estado del proyecto, riesgos, deuda técnica y
  prioridades para la próxima versión.
- Nuevo `CHANGELOG.md` con el detalle de cambios entre tags.
- README con guía completa de pruebas manuales: credenciales, usuarios, productos de ejemplo,
  IDs fijos y flujo `copy/paste` para todos los módulos.
- Nuevo `docs/frontend-propuesta.md` con la maqueta, arquitectura y plan de implementación
  del frontend web con Tailwind CSS + TypeScript.
- Sincronización de ramas: `main` y `Develop` quedan en el mismo commit para que `main` no
  esté adelantada.
- Sin cambios funcionales ni de esquema.

---

## [v1.0.3-mvp] — 2026-12-02 · Documentación

### Añadido

- README con el flujo de anulación, versión, tags y glosario actualizado.
- `docs/modelo-de-datos.md` y nota `DB POS` con:
  - Columnas de auditoría de anulación.
  - Migración `008`.
  - Flujo transaccional de anulación.
  - Consulta de ventas anuladas.
- Javadoc de `AnularVentaUseCase`, `VentaController`, `SecurityConfig`, `OpenApiConfig`,
  `VentaRepositoryAdapter` e `IVentaJpaRepository`.

### Cambiado

- Versión de OpenAPI a `1.0.2` (la API no cambió de comportamiento en este tag).
- Documentación de roles: el `Cajero` no puede anular ventas.

### Notas

- Release **solo de documentación**; no hay cambios de esquema ni de comportamiento.
- Incluye el merge de sincronización `main → Develop` (PR #3) sin cambios de código.

---

## [v1.0.2-mvp] — 2026-12-02 · Anulación de ventas

### Añadido

- Endpoint `POST /api/ventas/{ventaId}/anular`.
- Reglas:
  - Solo rol `Administrador`.
  - Solo ventas en estado `Completada`.
  - Solo si el turno de caja sigue abierto.
  - Motivo obligatorio (máximo 255 caracteres).
- Migración `008-anulacion-ventas`:
  - `ventas.fecha_anulacion`
  - `ventas.usuario_anulacion_id` (FK a `usuarios`)
  - `ventas.motivo_anulacion`
  - Índice `idx_ventas_usuario_anulacion`
  - Check `ck_ventas_anulacion`
- Reposición automática de stock y movimiento `ENTRADA` en el Kardex con motivo
  `Anulación TICK-XXXXXX`.
- Auditoría: fecha, usuario y motivo de la anulación.
- Pruebas nuevas: `AnularVentaUseCaseTest` y casos de anulación en `VentaTest`.
- Documentación inicial de la anulación.

### Cambiado

- Los reportes y el cierre de caja excluyen ventas `Anulada` (solo suman `Completada`).
- El detalle, los pagos y el ticket original se conservan para auditoría.

### Notas

- No reintegra pagos automáticamente; si el efectivo se devuelve, el arqueo se ajusta al
  excluir la venta.
- Pruebas: **106** (97 anteriores + 9 nuevas).
- Esquema: **8 migraciones**.

---

## [v1.0.1-mvp] — 2026-12-02 · Documentación

### Añadido

- README reescrito para desarrolladores junior:
  - Inicio rápido, arquitectura, flujo de una petición y cómo agregar un endpoint.
  - Flujo completo de venta, endpoints, errores, pruebas, troubleshooting y glosario.
- `docs/modelo-de-datos.md` con diccionario completo de las 13 tablas.
- Nota externa `DB POS` actualizada al esquema implementado.

### Cambiado

- Corrección de referencia “Swagger” por “Scalar” en `AuthController`.

### Notas

- Release **solo de documentación**; sin cambios de comportamiento ni de esquema.
- Pruebas: **97**.

---

## [v1.0.0-mvp] — 2026-12-02 · MVP inicial

### Añadido

- **Catálogo:** CRUD de categorías, marcas, proveedores y productos.
- **Inventario:** Kardex de entradas, salidas y ajustes con stock transaccional y lock
  pesimista.
- **Clientes:** CRUD con documento único y búsqueda.
- **Seguridad:** usuarios, roles, login JWT stateless, BCrypt y autorización por rol.
- **Caja:** apertura y cierre de turnos, un solo turno abierto y arqueo de efectivo.
- **Ventas:** ticket con detalle, pagos mixtos, impuestos, descuentos y descuento de stock.
- **Reportes:** resumen de ventas, ventas por método de pago, productos más vendidos,
  stock bajo, cierre por turno y ventas por día.
- **Documentación:** Scalar en `/scalar`, OpenAPI en `/v3/api-docs` y Swagger UI retirado.
- **Operación:** Actuator health, perfil `dev`, `.env.example` y manejo uniforme de errores
  `400`, `401`, `403`, `404`, `405`, `409`, `415` y `500`.

### Esquema

- 13 tablas de negocio.
- Migraciones `001` a `007`.
- Métodos de pago precargados: `Efectivo`, `Tarjeta`, `Transferencia`.
- Roles base y administrador inicial configurables por variables de entorno.

### Pruebas

- **97 pruebas** unitarias y de contexto.

---

## Cambios de esquema por versión

| Tag | Migraciones | Cambio de esquema |
|---|---|---|
| `v1.0.0-mvp` | `001`–`007` | Esquema completo del MVP |
| `v1.0.1-mvp` | — | Sin cambios |
| `v1.0.2-mvp` | `008` | Auditoría de anulación en `ventas` |
| `v1.0.3-mvp` | — | Sin cambios |
| No publicado | — | Sin cambios |

## Notas de actualización

- Al desplegar `v1.0.2-mvp` o superior, Liquibase aplica `008` automáticamente al arrancar.
- Las ventas anuladas dejan de sumar en reportes y cierre de caja.
- Para volver a una versión anterior, revisa el rollback del changeset `008` antes de
  degradar la base.

## Flujo de ramas

```
feature/*  →  Develop  →  main
```

Para que `main` no quede adelantada a `Develop`:

1. Integrar los cambios en `Develop`.
2. Avanzar `main` solo desde `Develop` (`git merge --ff-only Develop` o PR desde `Develop`).
3. Después de un merge con commit en `main`, sincronizar `Develop` con `main` antes de subir.

Ver [`docs/estado-y-pendientes.md`](docs/estado-y-pendientes.md) para el estado detallado y
las prioridades de la próxima versión.
