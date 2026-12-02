# Propuesta de frontend web — Tailwind CSS + TypeScript

> **Estado:** propuesta de diseño, sin código generado.
> **Backend:** API POS `v1.0.3-mvp` (API `1.0.2`).
> **Objetivo:** definir la arquitectura, las pantallas y el flujo de implementación del
> frontend web usando **TypeScript** y **Tailwind CSS**.

---

## 1. Objetivo y alcance

Construir una interfaz web para operar el POS desde una PC o tablet:

- Login con JWT.
- Venta táctil con búsqueda/escaneo, carrito y pagos mixtos.
- Apertura y cierre de caja.
- Historial de ventas, detalle y anulación.
- Catálogo, inventario y clientes.
- Reportes para administradores.
- Usuarios y roles para administradores.

El backend ya expone todo lo necesario; el frontend consume `/api` y no necesita cambios
obligatorios para el MVP.

---

## 2. Stack recomendado

**React 19 + TypeScript + Vite + Tailwind CSS 4 + shadcn/ui**

| Necesidad | Librería |
|---|---|
| Build | Vite |
| UI | Tailwind CSS + shadcn/ui (Radix) |
| Iconos | `lucide-react` |
| Estado del servidor | TanStack Query |
| Carrito y sesión | Zustand |
| Rutas | React Router |
| Formularios | React Hook Form + Zod |
| HTTP | Axios o `fetch` |
| Gráficos | Recharts |
| Toasts | Sonner |
| Fechas/dinero | `date-fns` + `Intl.NumberFormat` |

### ¿Por qué React?

El POS tiene estado complejo: carrito, pagos mixtos, modales, turno activo y tablas con
paginación. React + TanStack Query reducen el código manual de sincronización.

### Alternativas

| Opción | Cuándo usarla |
|---|---|
| **React + TS + Tailwind + shadcn/ui** | Recomendada para el POS completo |
| TS vanilla + Tailwind + DaisyUI/Flowbite | Si no se quiere framework; más trabajo para el carrito y el estado |
| Vue 3 + TS + Tailwind + shadcn-vue | Si el equipo prefiere Vue |

> Tailwind no incluye componentes. shadcn/ui copia componentes accesibles al proyecto; no es
> una dependencia de runtime pesada.

---

## 3. Decisiones de diseño

- **SPA**, no SSR: el POS prioriza rapidez y estado local.
- **Mobile-first**, pero optimizado para tablet/desktop.
- **Touch-friendly**: botones de al menos `44px`, totales grandes y alto contraste.
- **Carrito sticky** en desktop; panel inferior o `Sheet` en móvil.
- **Tema claro** por defecto; modo oscuro opcional.
- **Dinero con `tabular-nums`** y formato local (`es-AR`).
- **Server-first**: el backend calcula totales, impuestos y stock; el front solo previsualiza.
- **Errores visibles**: toasts para errores generales y mensajes junto al campo en formularios.

---

## 4. Estructura del proyecto

```
pos-web/
├── src/
│   ├── app/
│   │   ├── router.tsx
│   │   ├── providers.tsx
│   │   └── layouts/AppLayout.tsx
│   ├── features/
│   │   ├── auth/
│   │   │   ├── LoginPage.tsx
│   │   │   └── useLogin.ts
│   │   ├── pos/
│   │   │   ├── PosPage.tsx
│   │   │   ├── ProductGrid.tsx
│   │   │   ├── CartPanel.tsx
│   │   │   └── PaymentDialog.tsx
│   │   ├── cash/
│   │   ├── sales/
│   │   ├── products/
│   │   ├── inventory/
│   │   ├── clients/
│   │   ├── reports/
│   │   └── users/
│   ├── components/ui/       # shadcn/ui
│   ├── shared/
│   │   ├── api/
│   │   │   ├── client.ts
│   │   │   ├── endpoints.ts
│   │   │   └── types.ts
│   │   ├── stores/
│   │   │   ├── session.ts
│   │   │   └── cart.ts
│   │   ├── lib/
│   │   │   ├── money.ts
│   │   │   ├── dates.ts
│   │   │   └── permissions.ts
│   │   └── hooks/
│   └── main.tsx
├── vite.config.ts
├── .env.example
└── package.json
```

---

## 5. Configuración inicial

```bash
npm create vite@latest pos-web -- --template react-ts
cd pos-web

npm install tailwindcss @tailwindcss/vite
npm install @tanstack/react-query zustand react-router-dom \
  react-hook-form zod @hookform/resolvers axios recharts lucide-react sonner

npx shadcn@latest init
npx shadcn@latest add button card input dialog table badge select tabs sheet skeleton
```

`vite.config.ts`:

```ts
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
```

`src/index.css`:

```css
@import "tailwindcss";

@theme {
  --font-sans: "Inter", ui-sans-serif, system-ui, sans-serif;
  --color-brand-600: oklch(0.55 0.18 250);
  --radius-xl: 1rem;
}
```

> Si shadcn/ui aún no es compatible con Tailwind 4 en tu entorno, usar Tailwind 3.4 con
> `tailwind.config.js`. Para un proyecto nuevo, Tailwind 4 es la opción recomendada.

`VITE_API_URL` queda vacío en desarrollo para usar el proxy; en producción se apunta al
dominio de la API.

---

## 6. Tipos y cliente API

Los tipos deben reflejar los DTOs actuales:

```ts
export type Rol = 'Administrador' | 'Cajero';

export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEnSegundos: number;
  usuarioId: string;
  nombre: string;
  email: string;
  rol: Rol;
}

export interface Pagina<T> {
  contenido: T[];
  pagina: number;
  tamano: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface Producto {
  productoId: string;
  sku: string;
  codigoBarras?: string;
  nombre: string;
  categoriaId: string;
  categoriaNombre: string;
  marcaId?: string;
  marcaNombre?: string;
  proveedorId?: string;
  proveedorNombre?: string;
  presentacion?: string;
  precioCompra: number;
  precioVenta: number;
  tasaImpuesto: number;
  stockActual: number;
  stockMinimo: number;
  descuentoPorcentaje?: number;
  mostrarEnPos: boolean;
  estaActivo: boolean;
}

export interface MetodoPago {
  metodoPagoId: string;
  nombre: string;
}

export interface TurnoCaja {
  turnoCajaId: string;
  estado: 'Abierto' | 'Cerrado';
  montoInicial: number;
  fechaApertura: string;
  montoFinalSistema?: number;
  montoFinalReal?: number;
  diferencia?: number;
}
```

Cliente HTTP con JWT:

```ts
const API_URL = import.meta.env.VITE_API_URL ?? '';

export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = sessionStorage.getItem('pos_token');

  const res = await fetch(`${API_URL}${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init.headers,
    },
  });

  if (res.status === 401) {
    sessionStorage.removeItem('pos_token');
    window.location.href = '/login';
    throw new Error('Sesión expirada');
  }

  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(
      Array.isArray(body.errors) ? body.errors.join(', ') : body.errors ?? 'Error'
    );
  }

  return res.status === 204 ? (undefined as T) : res.json();
}
```

La sesión guarda `token`, `usuarioId`, `nombre`, `email` y `rol` en `sessionStorage`.
Ante `401` se limpia y se redirige al login.

---

## 7. Rutas y permisos

| Ruta | Pantalla | Rol |
|---|---|---|
| `/login` | Login | Público |
| `/pos` | Venta | Autenticado |
| `/caja` | Turno y cierre | Autenticado |
| `/ventas` | Historial y anulación | Autenticado (anular: admin) |
| `/productos` | Catálogo | Autenticado |
| `/inventario` | Kardex | Autenticado |
| `/clientes` | Clientes | Autenticado |
| `/reportes` | Reportes | Administrador |
| `/usuarios` | Usuarios y roles | Administrador |

Un `ProtectedRoute` valida el token y, si la ruta es de administrador, el rol. El menú
oculta Reportes y Usuarios para `Cajero`.

---

## 8. Wireframes

### 8.1 Login

```
┌──────────────────────────────────────────────┐
│                  API POS                     │
│                                              │
│  Correo      [ admin@pos.local          ]    │
│  Contraseña  [ ••••••••                 ]    │
│                                              │
│              [ Iniciar sesión ]              │
│                                              │
│  Demo: admin@pos.local / admin123            │
└──────────────────────────────────────────────┘
```

Componentes: `Card`, `Form`, `Input`, `Button`, `Alert`.

### 8.2 Layout principal

```
┌──────────────────────────────────────────────────────────────────────┐
│ POS │ Cajero: Ana │ Turno: Abierto 10:30 │ Reportes · Usuarios · Salir│
├────────────┬─────────────────────────────────────────────────────────┤
│ Venta      │                                                         │
│ Caja       │                  CONTENIDO                              │
│ Ventas     │                                                         │
│ Productos  │                                                         │
│ Inventario │                                                         │
│ Clientes   │                                                         │
│ Reportes   │  ← solo Administrador                                   │
│ Usuarios   │  ← solo Administrador                                   │
└────────────┴─────────────────────────────────────────────────────────┘
```

En móvil la navegación pasa a un `Sheet` lateral.

### 8.3 Pantalla de venta

```
┌────────────────────────────────────────────────────────────────────────────┐
│ [ Buscar o escanear código... ]           Turno: Abierto │ Caja: Ana      │
├──────────────────────────────────────────────┬─────────────────────────────┤
│ Categorías: [Todas] [Bebidas] [Limpieza]     │  CARRITO                    │
│                                              │                             │
│ ┌──────────┐ ┌──────────┐ ┌──────────┐       │  Agua 600 ml                │
│ │ BEB-001  │ │ BEB-002  │ │ BEB-003  │       │  2 × 2.000,00    4.000,00   │
│ │ Agua     │ │ Coca-Cola│ │ Pepsi    │       │  Coca-Cola 400 ml           │
│ │ 2.000,00 │ │ 3.000,00 │ │ 2.900,00 │       │  1 × 3.000,00    3.000,00   │
│ │ Stock 120│ │ Stock 80 │ │ Stock 60 │       │  ─────────────────────────  │
│ └──────────┘ └──────────┘ └──────────┘       │  Subtotal        7.000,00   │
│                                              │  Descuento           0,00   │
│ ┌──────────┐ ┌──────────┐ ┌──────────┐       │  Impuestos           0,00   │
│ │ BEB-004  │ │ BEB-005  │ │ BEB-006  │       │  TOTAL           7.000,00   │
│ └──────────┘ └──────────┘ └──────────┘       │                             │
│                                              │ [Limpiar] [Cobrar]          │
└──────────────────────────────────────────────┴─────────────────────────────┘
```

Comportamiento:

- Buscador con `GET /api/productos?q=`.
- Escáner: Enter en el buscador; si hay coincidencia exacta por SKU/código, agregar al carrito.
- Filtrar `mostrarEnPos` en el cliente.
- Si no hay turno abierto, mostrar banner **Abre caja para vender** y deshabilitar Cobrar.
- El total es una previsualización; el backend calcula el definitivo.

### 8.4 Modal de cobro

```
┌──────────────────────────────────────────────────┐
│ COBRAR                                           │
│ Total: 7.000,00                                  │
│                                                  │
│ Método       Monto        Referencia             │
│ [Efectivo ▾] [3.500,00]   [________]  [Agregar]  │
│ [Tarjeta  ▾] [3.500,00]   [REF-1___]  [Agregar]  │
│                                                  │
│ Pagado:   7.000,00                               │
│ Restante:     0,00                               │
│ Cambio:       0,00                               │
│                                                  │
│ [Cancelar]                  [Confirmar venta]    │
└──────────────────────────────────────────────────┘
```

- Confirmar solo si `sumaPagos === total`.
- Si el efectivo supera el total, mostrar cambio.
- Tras `201`, limpiar carrito, refrescar stock y mostrar el ticket.

### 8.5 Caja

```
┌──────────────────────────────────────────────────────────────┐
│ CAJA                                                         │
│                                                              │
│ Estado: Abierto desde 10:30 por Ana                          │
│ Monto inicial:        100,00                                 │
│ Ventas completadas:     1                                     │
│ Efectivo cobrado:   3.500,00                                 │
│ Efectivo esperado:  3.600,00                                 │
│                                                              │
│ [ Cerrar caja ]                                              │
└──────────────────────────────────────────────────────────────┘
```

Cierre:

```
┌──────────────────────────────────────────────┐
│ CERRAR CAJA                                  │
│ Esperado: 3.600,00                           │
│ Contado:  [ 3.600,00 ]                       │
│ Diferencia: 0,00                             │
│ [Cancelar]                 [Confirmar cierre]│
└──────────────────────────────────────────────┘
```

### 8.6 Ventas

```
┌──────────────────────────────────────────────────────────────────────┐
│ VENTAS      Buscar [__________]  Estado [Todas ▾]  [Hoy ▾]          │
├──────────┬────────────┬──────────────┬──────────┬────────┬──────────┤
│ Ticket   │ Fecha      │ Cliente      │ Total    │ Estado │ Acciones │
├──────────┼────────────┼──────────────┼──────────┼────────┼──────────┤
│ TICK-0005│ 12:30      │ Cliente Demo │ 7.000,00 │ Complet│ [Ver]    │
│ TICK-0004│ 11:10      │ Consumidor   │ 2.000,00 │ Anulada│ [Ver]    │
└──────────┴────────────┴──────────────┴──────────┴────────┴──────────┘
```

Detalle: cabecera, cliente, cajero, items, pagos y auditoría de anulación.
Botón **Anular** solo para `Administrador` y solo si el turno sigue abierto.

### 8.7 Reportes

```
┌──────────────────────────────────────────────────────────────────────┐
│ REPORTES          Desde [2026-12-01]  Hasta [2026-12-02]  [Aplicar]  │
│                                                                      │
│ ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐         │
│ │ Ventas     │ │ Total      │ │ Ticket prom│ │ Efectivo   │         │
│ │     1      │ │  7.000,00  │ │  7.000,00  │ │  3.500,00  │         │
│ └────────────┘ └────────────┘ └────────────┘ └────────────┘         │
│                                                                      │
│ [Gráfico de ventas por día]        [Pagos por método]                │
│                                                                      │
│ [Tabla productos más vendidos]     [Tabla stock bajo]                 │
└──────────────────────────────────────────────────────────────────────┘
```

### 8.8 Catálogo, inventario, clientes y usuarios

- **Productos:** tabla paginada + buscador + botón “Nuevo producto” + modal/drawer con
  formulario (SKU, código, nombre, categoría, marca, proveedor, precios, impuesto, stock,
  mínimo, descuento, mostrarEnPos, activo).
- **Inventario:** formulario de movimiento (`ENTRADA`, `SALIDA`, `AJUSTE`) + tabla Kardex
  filtrable por producto/tipo.
- **Clientes:** tabla + buscador por documento/nombre + formulario.
- **Usuarios/Roles:** solo admin; tabla, formulario, activo/inactivo y asignación de rol.

---

## 9. Componentes Tailwind/shadcn

| Componente | Uso |
|---|---|
| `Button`, `Input`, `Select`, `Form` | Formularios y acciones |
| `Card` | Productos, métricas, paneles |
| `Dialog` | Cobro, cierre de caja, anulación, formularios |
| `Table` | Ventas, productos, Kardex, clientes |
| `Badge` | Estado de venta, stock, roles |
| `Tabs` | Reportes y filtros |
| `Sheet` | Navegación móvil y carrito en pantallas chicas |
| `Skeleton` | Carga de tablas y productos |
| `Sonner` | Toasts de éxito/error |

Convenciones:

- `cn()` con `clsx` + `tailwind-merge` para clases condicionales.
- Variantes con `class-variance-authority` para botones/badges.
- No mezclar otra librería visual (Bootstrap, MUI, etc.).

---

## 10. Mapa pantalla → endpoints

| Pantalla | Endpoints |
|---|---|
| Login | `POST /api/auth/login` |
| Layout | `GET /api/turnos-caja/abierto` |
| POS | `GET /api/productos`, `POST /api/ventas` |
| Cobro | `GET /api/metodos-pago`, `POST /api/ventas` |
| Caja | `POST /api/turnos-caja/abrir`, `GET /abierto`, `PUT /{id}/cerrar`, `GET /api/reportes/cierre-turno/{id}` |
| Ventas | `GET /api/ventas`, `GET /{id}`, `GET /ticket/{ticket}`, `POST /{id}/anular` |
| Productos | CRUD `/api/productos`, `GET /api/categorias`, `/marcas`, `/proveedores` |
| Inventario | `POST/GET /api/movimientos-stock` |
| Clientes | CRUD `/api/clientes` |
| Reportes | `/api/reportes/*` (admin) |
| Usuarios | CRUD `/api/usuarios`, `/api/roles` (admin) |

---

## 11. Reglas de negocio en el frontend

- **Sin turno abierto no se vende.** Consultar al entrar y cachear; invalidar al abrir/cerrar.
- **Los pagos deben sumar exactamente el total.**
- **El backend es la autoridad** para precios, impuestos, descuentos y stock.
- **Stock:** mostrar badge y deshabilitar productos sin stock.
- **Anulación:** solo admin y turno abierto; pedir motivo.
- **Reportes:** solo admin; ocultar ruta y menú para `Cajero`.
- **Sesión:** token en `sessionStorage`; ante `401`, limpiar y volver al login.
- **JWT stateless:** un cambio de rol no invalida tokens ya emitidos; el front debe refrescar
  la sesión al reingresar.

---

## 12. Manejo de errores y estados

| Código | UI |
|---|---|
| `400` | Mostrar mensaje del backend (validación/regla) |
| `401` | Limpiar sesión y redirigir a login |
| `403` | Toast “No tenés permisos para esta acción” |
| `404` | Estado vacío / “No encontrado” |
| `409` | Marcar el campo duplicado y mostrar el mensaje |
| `415` | Error interno de configuración (no debería ocurrir) |
| `500` | Toast “Error del servidor” + opción reintentar |

Estados de carga con `Skeleton`; estados vacíos con mensaje y CTA; reintentos con TanStack
Query (`retry: 1` para mutaciones no idempotentes).

---

## 13. UX táctil y atajos

- Botones grandes: `h-11` o `h-12`.
- Totales: `text-2xl`/`text-3xl` y `tabular-nums`.
- Carrito sticky en desktop; `Sheet` en móvil.
- Atajos:
  - `F2` enfocar búsqueda.
  - `F4` abrir cobro.
  - `F8` limpiar carrito.
  - `Esc` cerrar modales.
- Confirmaciones destructivas (anular venta) con `AlertDialog`.
- Feedback inmediato al agregar productos (toast o animación).

---

## 14. Plan de implementación

| Fase | Alcance |
|---|---|
| 1 | Scaffold, Tailwind, shadcn, router, layout, login, sesión |
| 2 | POS: productos, carrito, cobro, apertura/cierre de caja |
| 3 | Ventas: historial, detalle, anulación; reportes |
| 4 | CRUDs: productos, inventario, clientes, usuarios/roles |
| 5 | Pruebas E2E, atajos, modo oscuro, pulido visual |
| 6 | PWA/offline opcional y despliegue |

---

## 15. Pruebas

- **Unitarias:** Vitest para stores, cálculos de dinero y helpers.
- **Componentes:** Testing Library para formularios y carrito.
- **E2E:** Playwright para login, venta, anulación y cierre de caja.
- **API real:** usar la guía de pruebas manuales del README o un entorno con seed.
- **Accesibilidad:** revisar foco, contraste y navegación por teclado.

---

## 16. Despliegue

Opciones:

1. **Separado:** frontend en Netlify/Vercel/NGINX y API en el servidor. Configurar
   `VITE_API_URL` y CORS por origen.
2. **Junto al backend:** compilar `dist/` y copiarlo a `src/main/resources/static` para que
   Spring lo sirva. Requiere fallback de SPA hacia `index.html`.
3. **Docker:** imagen de NGINX para el frontend y la API en otro contenedor.

Para el MVP, la opción 1 es la más simple; la 2 simplifica el despliegue si se quiere un
único artefacto.

---

## 17. Mejoras de API recomendadas

1. `GET /api/productos?mostrarEnPos=true` para no filtrar en el cliente.
2. Incluir `turnoEstado` o `puedeAnular` en `VentaResumenResponse`/`VentaResponse`.
3. Imágenes de producto (no están en el modelo actual).
4. Refresh token o revocación para sesiones largas.
5. CORS configurable por origen en producción.
6. Endpoint de ventas por cliente/cajero y reporte de anulaciones.

---

## 18. Decisiones pendientes

- Confirmar si el frontend será un repositorio separado o una carpeta `frontend/` dentro del
  repo actual.
- Definir identidad visual (logo, color primario, tipografía).
- Decidir si se necesita modo offline en la primera versión.
- Confirmar si se usará shadcn/ui o componentes propios con Tailwind.
- Definir si el despliegue será separado o servido por Spring Boot.
