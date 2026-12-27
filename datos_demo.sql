-- ============================================================
--  HOT-MAN · Datos de demostración
--  Uso:  mysql -u root -p hotel_manager < datos_demo.sql
--  Requiere haber cargado antes hotel_manager.sql
-- ============================================================
USE hotel_manager;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE registro;
TRUNCATE TABLE reservacion;
TRUNCATE TABLE habitacion;
TRUNCATE TABLE cliente;
DELETE FROM usuario WHERE nombre <> 'admin';
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- Usuarios demo (contraseñas con SHA-256, igual que UsuarioDAO)
--   admin     / holamundito   (Administrador)
--   recepcion / recepcion123  (Recepcionista)
--   analista  / analista123   (Analista)
--   sofia     / sofia123      (Administrador)
-- ------------------------------------------------------------
UPDATE usuario SET contrasena = SHA2('holamundito', 256) WHERE nombre = 'admin';
-- Deja primer_login = 0 para entrar directo a la demo; ponlo en 1 si quieres
-- probar el cambio de contraseña obligatorio del primer ingreso.
UPDATE usuario SET primer_login = 0 WHERE nombre = 'admin';

INSERT INTO usuario (nombre, contrasena, rol, primer_login) VALUES
('recepcion', SHA2('recepcion123', 256), 'Recepcionista', 0),
('analista',  SHA2('analista123', 256),  'Analista',      0),
('sofia',     SHA2('sofia123', 256),     'Administrador', 0);

-- ------------------------------------------------------------
-- Huéspedes
-- ------------------------------------------------------------
INSERT INTO cliente (id_cliente, nom_cliente, num_cliente) VALUES
(1,  'Ana Sofía Ramírez Ortega',        '55 1234 5678'),
(2,  'Carlos Eduardo Mendoza Ruiz',     '55 2345 6789'),
(3,  'María Fernanda López Castillo',   '55 3456 7890'),
(4,  'José Luis Hernández Vega',        '55 4567 8901'),
(5,  'Valeria Domínguez Santos',        '55 5678 9012'),
(6,  'Ricardo Axel Torres Navarro',     '55 6789 0123'),
(7,  'Paola Andrea Jiménez Ríos',       '55 7890 1234'),
(8,  'Miguel Ángel Flores Cárdenas',    '55 8901 2345'),
(9,  'Daniela Pérez Salazar',           '55 9012 3456'),
(10, 'Jorge Alberto Guzmán Ibarra',     '55 0123 4567'),
(11, 'Ximena Castillo Mora',            '55 1357 2468'),
(12, 'Luis Fernando Aguilar Reyes',     '55 2468 1357');

-- ------------------------------------------------------------
-- Habitaciones (24 en 4 pisos)
-- ------------------------------------------------------------
INSERT INTO habitacion (id_habitacion, num_habitacion, tipo, piso, precio_hora, num_capacidad, estado) VALUES
(1,  '101', 'Individual', 1,  420.00, 1, 'Disponible'),
(2,  '102', 'Individual', 1,  420.00, 1, 'Ocupada'),
(3,  '103', 'Doble',      1,  620.00, 2, 'Limpieza'),
(4,  '104', 'Doble',      1,  620.00, 2, 'Disponible'),
(5,  '105', 'Triple',     1,  860.00, 4, 'Disponible'),
(6,  '106', 'Triple',     1,  860.00, 4, 'Ocupada'),
(7,  '201', 'Individual', 2,  450.00, 1, 'Disponible'),
(8,  '202', 'Doble',      2,  660.00, 2, 'Ocupada'),
(9,  '203', 'Doble',      2,  660.00, 2, 'Disponible'),
(10, '204', 'Triple',     2,  920.00, 4, 'Limpieza'),
(11, '205', 'Triple',     2,  920.00, 4, 'Disponible'),
(12, '206', 'Individual', 2,  450.00, 1, 'Disponible'),
(13, '301', 'Individual', 3,  480.00, 1, 'Ocupada'),
(14, '302', 'Doble',      3,  700.00, 2, 'Disponible'),
(15, '303', 'Doble',      3,  700.00, 2, 'Disponible'),
(16, '304', 'Triple',     3,  980.00, 4, 'Disponible'),
(17, '305', 'Triple',     3,  980.00, 4, 'Mantenimiento'),
(18, '306', 'Individual', 3,  480.00, 1, 'Ocupada'),
(19, '401', 'Doble',      4,  760.00, 2, 'Ocupada'),
(20, '402', 'Doble',      4,  760.00, 2, 'Disponible'),
(21, '403', 'Individual', 4,  520.00, 1, 'Disponible'),
(22, '404', 'Individual', 4,  520.00, 1, 'Limpieza'),
(23, '405', 'Triple',     4, 1050.00, 4, 'Ocupada'),
(24, '406', 'Triple',     4, 1050.00, 4, 'Disponible');

-- ------------------------------------------------------------
-- Reservaciones activas (terminan en el futuro para que la
-- verificación automática de expiración no las cierre)
-- ------------------------------------------------------------
INSERT INTO reservacion (id_reservacion, id_cliente, id_habitacion, fecha_res, fecha_inicio, fecha_fin, periodo, precio_total, estado) VALUES
(1, 1,  2, NOW() - INTERVAL 2 HOUR,  NOW() - INTERVAL 2 HOUR,   NOW() + INTERVAL 3 HOUR,   5.00, 2100.00, 'Activa'),
(2, 3,  6, NOW() - INTERVAL 1 HOUR,  NOW() - INTERVAL 1 HOUR,   NOW() + INTERVAL 4 HOUR,   5.00, 4300.00, 'Activa'),
(3, 5,  8, NOW() - INTERVAL 3 HOUR,  NOW() - INTERVAL 3 HOUR,   NOW() + INTERVAL 2 HOUR,   5.00, 3300.00, 'Activa'),
(4, 6,  13, NOW() - INTERVAL 30 MINUTE, NOW() - INTERVAL 30 MINUTE, NOW() + INTERVAL 3 HOUR, 3.50, 1680.00, 'Activa'),
(5, 9,  19, NOW() - INTERVAL 4 HOUR, NOW() - INTERVAL 4 HOUR,   NOW() + INTERVAL 2 HOUR,   6.00, 4560.00, 'Activa'),
(6, 11, 23, NOW() - INTERVAL 1 HOUR, NOW() - INTERVAL 1 HOUR,   NOW() + INTERVAL 7 HOUR,   8.00, 8400.00, 'Activa'),
(7, 12, 18, NOW() - INTERVAL 15 MINUTE, NOW() - INTERVAL 15 MINUTE, NOW() + INTERVAL 4 HOUR, 4.25, 2040.00, 'Activa');

-- ------------------------------------------------------------
-- Reservaciones concluidas
-- ------------------------------------------------------------
INSERT INTO reservacion (id_reservacion, id_cliente, id_habitacion, fecha_res, fecha_inicio, fecha_fin, periodo, precio_total, estado) VALUES
(8,  2,  1,  NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY + INTERVAL 4 HOUR, 4.00, 1680.00, 'Concluida'),
(9,  4,  4,  NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY + INTERVAL 6 HOUR, 6.00, 3720.00, 'Concluida'),
(10, 7,  5,  NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY + INTERVAL 8 HOUR, 8.00, 6880.00, 'Concluida'),
(11, 8,  7,  NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY + INTERVAL 5 HOUR, 5.00, 2250.00, 'Concluida'),
(12, 10, 9,  NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY + INTERVAL 3 HOUR, 3.00, 1980.00, 'Concluida'),
(13, 1,  11, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 8 DAY + INTERVAL 7 HOUR, 7.00, 6440.00, 'Concluida'),
(14, 3,  12, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY + INTERVAL 2 HOUR, 2.00, 900.00,  'Concluida'),
(15, 5,  14, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 10 DAY + INTERVAL 5 HOUR, 5.00, 3500.00, 'Concluida'),
(16, 9,  15, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 11 DAY + INTERVAL 4 HOUR, 4.00, 2800.00, 'Concluida'),
(17, 11, 20, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 12 DAY + INTERVAL 6 HOUR, 6.00, 4560.00, 'Concluida');

-- ------------------------------------------------------------
-- Reservaciones canceladas
-- ------------------------------------------------------------
INSERT INTO reservacion (id_reservacion, id_cliente, id_habitacion, fecha_res, fecha_inicio, fecha_fin, periodo, precio_total, estado) VALUES
(18, 7, 21, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY + INTERVAL 3 HOUR, 3.00, 1560.00, 'Cancelada'),
(19, 2, 24, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY + INTERVAL 4 HOUR, NOW() - INTERVAL 5 DAY + INTERVAL 7 HOUR, 3.00, 3150.00, 'Cancelada');

-- ------------------------------------------------------------
-- Registros de check-in (bitácora de ingresos)
-- ------------------------------------------------------------
INSERT INTO registro (id_cliente, id_reservacion, id_habitacion, hora_reg, fecha_reg)
SELECT r.id_cliente, r.id_reservacion, r.id_habitacion, TIME(r.fecha_inicio), DATE(r.fecha_inicio)
FROM reservacion r
WHERE r.estado = 'Concluida';
