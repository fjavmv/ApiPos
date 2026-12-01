-- Seed de datos de prueba para API POS.
-- Pobla catálogos y productos con datos de ejemplo.
-- Idempotente: puede ejecutarse varias veces sin duplicar registros.
--
-- Uso:
--   docker exec -i pos-postgres psql -U postgres -d pos_db -v ON_ERROR_STOP=1 -f - < scripts/seed-datos-prueba.sql

-- Catálogos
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

-- Productos (dependen de los catálogos anteriores)
INSERT INTO productos (
    producto_id, sku, codigo_barras, nombre, descripcion,
    categoria_id, marca_id, proveedor_id,
    presentacion, precio_compra, precio_venta, tasa_impuesto,
    stock_actual, stock_minimo, descuento_porcentaje,
    mostrar_en_pos, esta_activo, fecha_alta, ultima_actualizacion
) VALUES
    ('a0000000-0000-0000-0000-000000000001', 'BEB-001', '7501000000001', 'Agua Cristal 600 ml',         'Agua purificada sin gas',              '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Botella 600 ml',   1200.00,  2000.00,  0.00, 120, 24, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000002', 'BEB-002', '7501000000002', 'Coca-Cola 400 ml',            'Gaseosa sabor cola',                   '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Botella 400 ml',   1800.00,  3000.00,  0.00,  80, 24, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000003', 'BEB-003', '7501000000003', 'Pepsi 400 ml',                'Gaseosa sabor cola',                   '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Botella 400 ml',   1700.00,  2900.00,  0.00,  60, 24,   5.00, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000004', 'BEB-004', '7501000000004', 'Jugo Hit Naranja 500 ml',     'Jugo de fruta',                        '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Botella 500 ml',   2200.00,  3500.00,  0.00,  40, 12, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000005', 'BEB-005', '7501000000005', 'Gatorade Azul 500 ml',        'Bebida isotónica',                     '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Botella 500 ml',   2500.00,  4000.00,  0.00,  50, 12, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000006', 'BEB-006', '7501000000006', 'Red Bull 250 ml',             'Bebida energizante',                   '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Lata 250 ml',      4800.00,  6500.00,  0.00,  36, 12, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000007', 'BEB-007', '7501000000007', 'Leche Entera 1 L',            'Leche UHT entera',                     '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Caja 1 L',         2800.00,  4200.00,  0.00,  48, 12, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000008', 'BEB-008', '7501000000008', 'Café Molido 250 g',           'Café tostado y molido',                '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Bolsa 250 g',      7500.00, 10500.00,  0.00,  30, 10, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000009', 'BEB-009', '7501000000009', 'Té Verde 25 sobres',          'Té verde en sobres',                   '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Caja 25 sobres',   4200.00,  6200.00,  0.00,  25,  8, NULL, true, true, NOW(), NOW()),
    ('a0000000-0000-0000-0000-000000000010', 'BEB-010', '7501000000010', 'Agua con Gas 1.5 L',          'Agua mineral con gas',                 '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'Botella 1.5 L',    1500.00,  2500.00,  0.00,  70, 24, NULL, true, true, NOW(), NOW())
ON CONFLICT (sku) DO NOTHING;
