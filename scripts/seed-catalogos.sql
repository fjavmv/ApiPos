-- Seed de catálogos: una categoría, una marca y un proveedor de ejemplo.
-- Idempotente: puede ejecutarse varias veces sin duplicar registros.

INSERT INTO categorias (categoria_id, nombre, esta_activo, fecha_alta, ultima_actualizacion)
VALUES ('11111111-1111-1111-1111-111111111111', 'Bebidas', true, NOW(), NOW())
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO marcas (marca_id, nombre, esta_activo, fecha_alta, ultima_actualizacion)
VALUES ('22222222-2222-2222-2222-222222222222', 'Marca Demo', true, NOW(), NOW())
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO proveedores (proveedor_id, nombre, documento_fiscal, direccion, telefono, email, contacto, esta_activo, fecha_alta, ultima_actualizacion)
SELECT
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
WHERE NOT EXISTS (
    SELECT 1 FROM proveedores WHERE nombre = 'Proveedor Demo'
);
