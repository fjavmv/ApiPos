# Estado del proyecto y pendientes

> **Versión analizada:** `v1.0.3-mvp` (API `1.0.2`)
> **Fecha:** 2026-12-03
> **Alcance:** backend del POS (API REST)

---

## 1. Resumen ejecutivo

El proyecto es un **MVP funcional de backend para un POS**. Cubre el ciclo completo de
operación de una caja: catálogo, inventario, clientes, seguridad, apertura/cierre de turno,
venta con pagos mixtos, anulación auditada y reportes.

**Fortalezas**

- Separación clara por capas (dominio, aplicación, infraestructura, web).
- Operaciones críticas transaccionales: venta, anulación y movimientos de stock.
- Seguridad JWT con roles y contraseñas BCrypt.
- Esquema versionado con Liquibase y validado con `ddl-auto=validate`.
- 116 pruebas automatizadas y documentación para dev junior.
- Documentación interactiva con Scalar y health check.

**Brechas principales**

- No hay devolución de mercancía/reembolso de pagos ni notas de crédito. El cambio de efectivo del cobro sí está implementado.
- Los métodos de pago están precargados y no tienen CRUD.
- Una sola caja física y una sola sucursal.
- No hay CI/CD, pruebas HTTP automatizadas ni observabilidad de producción.
- JWT no se puede revocar antes de su expiración.

**Conclusión:** el MVP sirve para un **piloto controlado en una sola caja**. Antes de
producción con múltiples cajas o sucursales conviene cerrar devoluciones, CI/CD y
observabilidad.

---

## 2. Estado por área

| Área | Estado | Implementado | Pendiente |
|---|---|---|---|
| Catálogo | ✅ Completo | CRUD de categorías, marcas, proveedores y productos; búsqueda y borrado lógico | Imágenes, variantes, unidades de medida |
| Inventario | ✅ Completo | Kardex de entradas, salidas y ajustes; stock transaccional con lock | Reservas de stock, transferencias entre depósitos |
| Clientes | ✅ Completo | CRUD, documento único, búsqueda | Historial de compras por cliente en la API |
| Seguridad | ✅ Completo | JWT HS256, BCrypt, roles `Administrador` y `Cajero`, bootstrap de admin | Refresh tokens, revocación, política de contraseñas, rate limiting |
| Caja | ✅ Completo | Apertura/cierre, un solo turno abierto, arqueo de efectivo | Múltiples cajas, movimientos de caja (ingresos/egresos), auditoría de billetes |
| Ventas | ✅ Completo | Ticket, detalle, pagos mixtos, impuestos, descuentos, cambio de efectivo, stock y Kardex | Devoluciones de mercancía, notas de crédito, venta pendiente, reservas |
| Anulación | ✅ Completo | Solo admin, turno abierto, motivo, auditoría, reposición de stock | Reintegro automático de pagos |
| Reportes | 🟡 Parcial | Resumen, medios de pago, más vendidos, stock bajo, cierre de turno, ventas por día | Exportación CSV/PDF, ventas por cliente/cajero, ganancia, anulaciones |
| Documentación | ✅ Completo | README, guía de datos, changelog, Scalar, Javadoc, guía de pruebas manuales y propuesta de frontend | Guía de despliegue y runbook de producción |
| Pruebas | 🟡 Parcial | 116 pruebas unitarias y de contexto | Pruebas HTTP de integración, Testcontainers, carga y concurrencia |
| Despliegue | 🟡 Parcial | Jar ejecutable, Docker Compose para PostgreSQL, health check | Dockerfile de la app, CI/CD, backups, métricas, logs estructurados |

Leyenda: ✅ completo para el MVP · 🟡 parcial · ❌ pendiente.

---

## 3. Calidad y verificación actual

- `./mvnw test` → **116 pruebas, 0 fallos**.
- `ApiApplicationTests` carga el contexto real, aplica Liquibase y valida el esquema.
- Verificación manual documentada para:
  - Catálogo, inventario, clientes y seguridad.
  - Venta con pagos mixtos y descuento de stock.
  - Venta en efectivo con `montoRecibido` y `cambioEntregado` persistidos.
  - Rechazo de efectivo insuficiente y de cambio en pagos no efectivos.
  - Reportes y cierre de caja.
  - Anulación: permisos, stock, Kardex, doble anulación y turno cerrado.
- Arranque desde una base vacía con las **9 migraciones** y `ddl-auto=validate`.
- Empaquetado y ejecución con `java -jar` verificados.

**Brechas de calidad**

- No hay pruebas HTTP automatizadas de controllers/seguridad.
- No hay pruebas de concurrencia reales (aunque el código usa locks pesimistas).
- No hay análisis estático, cobertura ni escaneo de dependencias.
- No hay CI que ejecute pruebas en cada push.

---

## 4. Deuda técnica y riesgos

### Alta prioridad

1. **Devoluciones y reembolsos**
   - La anulación repone stock, pero no registra el reintegro del pago.
   - Si se devuelve efectivo, el arqueo cuadra porque la venta se excluye; si no se devuelve,
     aparece un sobrante.
   - No existe nota de crédito ni devolución parcial.

2. **Métodos de pago sin CRUD**
   - Están precargados por Liquibase. Agregar uno requiere migración.

3. **JWT sin revocación**
   - Un token emitido conserva roles hasta expirar (8 h por defecto).
   - Desactivar un usuario no invalida sus tokens vigentes.

4. **Una sola caja/sucursal**
   - El índice único de turno abierto asume una caja física.
   - No hay `sucursal_id` ni `caja_id`.

### Media prioridad

5. **Datos históricos no congelados**
   - `detalle_ventas` congela precio, descuento y subtotal, pero el nombre/SKU se leen del
     producto actual.
   - `ventas` no guarda nombre/documento del cliente; se leen del cliente actual.
   - Un cambio de nombre altera la presentación histórica del ticket.

6. **Reportes limitados**
   - No hay exportación, ganancia por producto, ventas por cliente/cajero ni reporte de
     anulaciones.
   - La ganancia requeriría congelar el costo histórico en `detalle_ventas`.

7. **Observabilidad y operación**
   - Solo hay `traceId` y health check.
   - Faltan métricas, logs estructurados, alertas y backups documentados.

8. **Seguridad**
   - CORS abierto a cualquier origen (`*`).
   - Sin rate limiting ni bloqueo por intentos fallidos.
   - Sin política de complejidad de contraseñas.

### Baja prioridad

9. `pin` de usuarios reservado y sin uso.
10. Estado `Pendiente` de venta definido pero no utilizado.
11. Sin versionado de API (`/api/v1`).
12. Sin Dockerfile de la aplicación ni pipeline CI/CD.
13. Zona horaria asumida entre servidor y base; falta configuración explícita.

---

## 5. Pendientes para la próxima versión (`v1.1.0`)

### Prioridad 0 — Negocio

1. **Devoluciones y reembolsos**
   - Nueva tabla `devoluciones_venta` (o `movimientos_pago`) con venta, usuario, fecha,
     motivo, método, monto y referencia.
   - Devolución total o parcial.
   - Reposición de stock y movimiento `ENTRADA` en el Kardex.
   - Estado de venta `Devuelta parcial` o cálculo derivado.
   - Reporte de devoluciones y su impacto en caja.

2. **Reporte de anulaciones**
   - Ventas anuladas por rango, usuario y motivo.
   - Totales anulados y su impacto en ventas netas.

### Prioridad 1 — Producto y calidad

3. **CRUD de métodos de pago** (con borrado lógico y validación de uso).
4. **Pruebas de integración HTTP** con Testcontainers y MockMvc.
5. **CI/CD** (GitHub Actions): build, tests, análisis y publicación de imagen.
6. **Dockerfile** multi-stage y `docker compose` con la app.
7. **Exportación CSV** de los reportes existentes.

### Prioridad 2 — Escala y operación

8. **Multi-caja y multi-sucursal** (`sucursal_id`, `caja_id`, turnos por caja).
9. **Refresh tokens o revocación** de JWT.
10. **Observabilidad**: métricas, logs estructurados, alertas y trazas.
11. **Reportes adicionales**: ventas por cliente, por cajero y ganancia (con costo histórico).
12. **Endurecimiento de seguridad**: CORS configurable, rate limiting, política de passwords.

### Prioridad 3 — Evolución

13. Versionado de API (`/api/v1`).
14. Sincronización offline / multi-terminal.
15. Multi-tenant.

---

## 6. Roadmap sugerido

| Versión | Objetivo | Contenido principal |
|---|---|---|
| `v1.1.0` | Cerrar el ciclo de venta | Devoluciones/reembolsos, reporte de anulaciones, métodos de pago, pruebas HTTP, CI |
| `v1.2.0` | Escalar la operación | Multi-caja/sucursal, reportes adicionales, observabilidad, hardening |
| `v2.0.0` | Plataforma | API versionada, offline/multi-terminal, multi-tenant |

---

## 7. Definición de terminado (DoD)

Para cada funcionalidad nueva:

- [ ] Caso de uso con reglas de negocio en el dominio.
- [ ] Migración Liquibase nueva (nunca editar una aplicada).
- [ ] Endpoint con validación de DTO y permisos.
- [ ] Pruebas unitarias del caso de uso y del dominio.
- [ ] Prueba manual del flujo completo.
- [ ] Documentación en README, `docs/modelo-de-datos.md` y `CHANGELOG.md`.
- [ ] Sin datos de prueba residuales en la base.
- [ ] `./mvnw test` en verde.

---

## 8. Flujo de ramas y releases

```
feature/*  →  Develop  →  main
```

Regla para que `main` no quede adelantada a `Develop`:

1. Desarrollar en `feature/*` y fusionar en `Develop`.
2. Avanzar `main` **solo desde `Develop`** con fast-forward:

   ```bash
   git checkout main
   git merge --ff-only Develop
   ```

3. Si se usa un merge con commit en `main`, sincronizar `Develop` con `main` antes de subir:

   ```bash
   git checkout Develop
   git merge --ff-only main
   ```

4. Publicar ambas ramas:

   ```bash
   git push origin Develop main --follow-tags
   ```

5. Verificar que `main` no esté adelantada:

   ```bash
   git rev-list --left-right --count main...Develop
   # 0    0  → mismo commit
   # 0    N  → Develop adelantada (correcto)
   # N    0  → main adelantada (evitar)
   ```

Con este documento, `main` y `Develop` quedan apuntando al mismo commit.

---

## 9. Cómo mantener este documento

- Actualizarlo al cerrar cada release.
- Mover los pendientes completados a `CHANGELOG.md`.
- Revisar prioridades con el negocio antes de planificar la siguiente versión.
- No duplicar detalle de endpoints: el README es la referencia funcional.
