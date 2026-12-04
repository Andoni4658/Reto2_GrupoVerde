-- ============================================================
-- Datos de prueba para decasport_erp (MySQL 8)
-- Ejecutar DESPUÉS de decasport_mysql.sql.
-- INSERT IGNORE: si un dato ya existe (mismo email, código o NIF),
-- se lo salta sin dar error, así que se puede ejecutar varias veces.
-- ============================================================

USE decasport_erp;

-- Usuario para entrar en el ERP
--   Email:      ane@decasport.es
--   Contraseña: 1234  (se guarda su hash SHA-256, no la contraseña)
INSERT IGNORE INTO usuarios (nombre, email, password_hash, departamento, activo) VALUES
('Ane Lagos', 'ane@decasport.es',
 '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'Ventas', TRUE);

-- Productos del inventario
INSERT IGNORE INTO productos (codigo, nombre, tipo_producto, precio_venta, precio_compra, stock_actual, stock_minimo) VALUES
('ART001', 'Camiseta de equipo', 'Camisetas',  19.95,  9.00, 40, 10),
('ART002', 'Pantalón corto',     'Pantalones', 14.50,  6.50, 30, 10),
('ART003', 'Balón de fútbol',    'Balones',    24.90, 12.00, 15,  5);

-- Cliente asignado al usuario de prueba
INSERT IGNORE INTO clientes (nombre, nif, email, telefono, ciudad, pais, usuario_comercial_id)
SELECT 'Club Deportivo Urumea', 'G20000001', 'urumea@clubes.es', '943000001', 'Donostia', 'España', id
FROM usuarios WHERE email = 'ane@decasport.es';
