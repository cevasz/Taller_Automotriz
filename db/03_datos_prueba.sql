-- =====================================================================
-- Script 03: DATOS DE PRUEBA - Taller de reparación automotriz (PostgreSQL)
-- Orden según dependencias de llaves foráneas:
--   1. roles            (no depende de nada)
--   2. usuarios         -> roles
--   3. modelos          (no depende de nada)
--   4. vehiculos        -> modelos
--   5. repuestos        (no depende de nada)
--   6. repuestos_modelos -> repuestos, modelos
--   7. reparaciones     -> vehiculos, usuarios
-- Los ids son IDENTITY (autoincrementables), por eso no se insertan;
-- las llaves foráneas se resuelven con subconsultas por campos únicos
-- (mismo estilo del proyecto de la biblioteca).
--
-- ADVERTENCIA: este script BORRA los datos de prueba anteriores y los
-- recarga (TRUNCATE con reinicio de ids). Los datos reales que se hayan
-- registrado desde la aplicación TAMBIÉN se borran.
--
-- Contraseñas (hash BCrypt, compatibles con BCryptPasswordEncoder):
--   admin.taller@gmail.com  -> Admin123*
--   mecanicos de prueba     -> Mecanico123*
-- =====================================================================

BEGIN;

-- Limpieza de datos previos ----------------------------------------------
-- TRUNCATE ... RESTART IDENTITY reinicia los contadores: los ids vuelven a
-- empezar en 1 aunque antes se haya ejecutado 02_datos_iniciales.sql.
TRUNCATE TABLE reparaciones, repuestos_modelos, repuestos, vehiculos,
               modelos, usuarios, roles RESTART IDENTITY;

-- 1. ROLES ---------------------------------------------------------------
INSERT INTO roles (nombre_rol) VALUES
    ('ADMINISTRADOR'),
    ('MECANICO');

-- 2. USUARIOS (1 administrador + 3 mecánicos) ----------------------------
INSERT INTO usuarios (nombres, apellido, telefono, gmail, clave, estado_usuario, id_rol) VALUES
    ('Admin',   'Taller',   '3000000000', 'admin.taller@gmail.com',     '$2a$10$Y2MJDqEbnryxolJduBlu8.j1gVfDKno43Vib3JGDoTX1JcQhF7loa', TRUE,  (SELECT id_rol FROM roles WHERE nombre_rol = 'ADMINISTRADOR')),
    ('Camilo',  'Rodríguez','3011111111', 'camilo.rodriguez@gmail.com', '$2a$10$iwSt.40o3qsSYC7TGoA7YuQoVUQHdRZOfKxt4q5qRf3.6c9co9x52', TRUE,  (SELECT id_rol FROM roles WHERE nombre_rol = 'MECANICO')),
    ('Diana',   'Fuentes',  '3022222222', 'diana.fuentes@gmail.com',    '$2a$10$iwSt.40o3qsSYC7TGoA7YuQoVUQHdRZOfKxt4q5qRf3.6c9co9x52', TRUE,  (SELECT id_rol FROM roles WHERE nombre_rol = 'MECANICO')),
    ('Óscar',   'Villalba', '3033333333', 'oscar.villalba@gmail.com',  '$2a$10$iwSt.40o3qsSYC7TGoA7YuQoVUQHdRZOfKxt4q5qRf3.6c9co9x52', TRUE,  (SELECT id_rol FROM roles WHERE nombre_rol = 'MECANICO'));

-- 3. MODELOS (RN-04: marca + nombre únicos) -------------------------------
-- El Chevrolet Spark está dado de baja (RN-11: ejemplo de baja lógica).
INSERT INTO modelos (nombre_modelo, marca, estado_modelo) VALUES
    ('Corolla', 'Toyota',     TRUE),
    ('Logan',   'Renault',    TRUE),
    ('Spark',   'Chevrolet',  FALSE),
    ('CX-5',    'Mazda',      TRUE),
    ('Ranger',  'Ford',       TRUE),
    ('Sentra',  'Nissan',     TRUE),
    ('Tucson',  'Hyundai',    TRUE),
    ('Picanto', 'Kia',        TRUE),
    ('Duster',  'Renault',    TRUE),
    ('Hilux',   'Toyota',     TRUE);

-- 4. VEHICULOS (RN-01: placa ABC-123 única; RN-02: color del catálogo) ---
-- Las placas BLANCA son de servicio público (taxis).
-- El Hilux JUY-571 está dado de baja (RN-11) y por eso no tiene reparaciones.
INSERT INTO vehiculos (placa, color_placa, nombre_dueno, documento_dueno, telefono_dueno, estado_vehiculo, id_modelo) VALUES
    ('BKX-482', 'AMARILLA', 'María Fernanda Gómez',    '1030456789', '3101234567', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Toyota'    AND nombre_modelo = 'Corolla')),
    ('GHT-129', 'AMARILLA', 'Andrés Camilo Rojas',     '1020876543', '3112345678', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Renault'   AND nombre_modelo = 'Logan')),
    ('QWZ-753', 'AMARILLA', 'Luz Adriana Peña',        '52987654',   '3123456789', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Mazda'     AND nombre_modelo = 'CX-5')),
    ('TRV-907', 'BLANCA',   'Jorge Eliécer Muñoz',     '79654321',   '3134567890', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Renault'   AND nombre_modelo = 'Logan')),
    ('PMD-334', 'BLANCA',   'Alfonso Delgado',         '19543267',   '3145678901', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Kia'       AND nombre_modelo = 'Picanto')),
    ('LKS-660', 'AMARILLA', 'Sandra Milena Álvarez',   '1031876542', '3156789012', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Nissan'    AND nombre_modelo = 'Sentra')),
    ('NCF-018', 'AMARILLA', 'Ricardo Alexander Pinto', '71987654',   '3167890123', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Ford'      AND nombre_modelo = 'Ranger')),
    ('WSD-245', 'AMARILLA', 'Catalina Restrepo',       '1015768432', '3178901234', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Hyundai'   AND nombre_modelo = 'Tucson')),
    ('JUY-571', 'AMARILLA', 'Fabián Ernesto Salazar',  '80123456',   '3189012345', FALSE, (SELECT id_modelo FROM modelos WHERE marca = 'Toyota'    AND nombre_modelo = 'Hilux')),
    ('RNB-826', 'AMARILLA', 'Verónica Castillo',       '1045678901', '3190123456', TRUE,  (SELECT id_modelo FROM modelos WHERE marca = 'Renault'   AND nombre_modelo = 'Duster'));

-- 5. REPUESTOS (RN-05: EAN 13 dígitos único; RN-06: precio > 0, stock >= 0) -
-- La correa de distribución está dada de baja con stock 0 (RN-11).
-- La batería (5) y el filtro de aire (3) quedan con stock bajo para la
-- funcionalidad del dashboard (stock menor o igual a 5).
INSERT INTO repuestos (nombre, descripcion, precio, ean, stock, imagen, estado_repuesto) VALUES
    ('Pastillas de freno delanteras', 'Juego de 4 pastillas cerámicas',                 145000.00, '7701234000011', 12, '/img/pastillas_freno.jpg',   TRUE),
    ('Filtro de aceite',              'Filtro estándar para motores 1.6L a 2.0L',        28000.00, '7701234000028', 35, '/img/filtro_aceite.jpg',    TRUE),
    ('Batería 12V 45Ah',              'Batería libre de mantenimiento',                 389000.00, '7701234000035',  5, '/img/bateria_12v.jpg',     TRUE),
    ('Bujías de iridio',              'Juego de 4 bujías de iridio',                     96000.00, '7701234000042', 20, '/img/bujias_iridio.jpg',    TRUE),
    ('Amortiguador delantero',        'Amortiguador hidráulico (unidad)',               210000.00, '7701234000059',  8, '/img/amortiguador.jpg',    TRUE),
    ('Correa de distribución',         'Kit de correa con tensor',                      175000.00, '7701234000066',  0, '/img/correa_distribucion.jpg', FALSE),
    ('Disco de freno ventilado',      'Par de discos delanteros ventilados',            260000.00, '7701234000073', 10, '/img/disco_freno.jpg',     TRUE),
    ('Aceite sintético 5W-30',        'Envase de 1 litro',                               48000.00, '7701234000080', 48, '/img/aceite_5w30.jpg',     TRUE),
    ('Filtro de aire',                'Filtro de aire tipo panel',                       35000.00, '7701234000097',  3, '/img/filtro_aire.jpg',     TRUE),
    ('Alternador 90A',                'Alternador reconstruido',                        520000.00, '7701234000103',  6, '/img/alternador_90a.jpg',  TRUE);

-- 6. REPUESTOS_MODELOS (relación muchos a muchos, RN-07) ------------------
INSERT INTO repuestos_modelos (id_repuesto, id_modelo) VALUES
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000011'), (SELECT id_modelo FROM modelos WHERE marca = 'Toyota'   AND nombre_modelo = 'Corolla')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000011'), (SELECT id_modelo FROM modelos WHERE marca = 'Nissan'   AND nombre_modelo = 'Sentra')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000011'), (SELECT id_modelo FROM modelos WHERE marca = 'Renault'  AND nombre_modelo = 'Logan')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000028'), (SELECT id_modelo FROM modelos WHERE marca = 'Toyota'   AND nombre_modelo = 'Corolla')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000028'), (SELECT id_modelo FROM modelos WHERE marca = 'Renault'  AND nombre_modelo = 'Logan')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000028'), (SELECT id_modelo FROM modelos WHERE marca = 'Renault'  AND nombre_modelo = 'Duster')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000035'), (SELECT id_modelo FROM modelos WHERE marca = 'Kia'      AND nombre_modelo = 'Picanto')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000035'), (SELECT id_modelo FROM modelos WHERE marca = 'Renault'  AND nombre_modelo = 'Logan')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000042'), (SELECT id_modelo FROM modelos WHERE marca = 'Toyota'   AND nombre_modelo = 'Corolla')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000042'), (SELECT id_modelo FROM modelos WHERE marca = 'Nissan'   AND nombre_modelo = 'Sentra')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000059'), (SELECT id_modelo FROM modelos WHERE marca = 'Mazda'    AND nombre_modelo = 'CX-5')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000059'), (SELECT id_modelo FROM modelos WHERE marca = 'Hyundai'  AND nombre_modelo = 'Tucson')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000073'), (SELECT id_modelo FROM modelos WHERE marca = 'Ford'     AND nombre_modelo = 'Ranger')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000073'), (SELECT id_modelo FROM modelos WHERE marca = 'Toyota'   AND nombre_modelo = 'Hilux')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000080'), (SELECT id_modelo FROM modelos WHERE marca = 'Toyota'   AND nombre_modelo = 'Hilux')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000097'), (SELECT id_modelo FROM modelos WHERE marca = 'Renault'  AND nombre_modelo = 'Logan')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000097'), (SELECT id_modelo FROM modelos WHERE marca = 'Kia'      AND nombre_modelo = 'Picanto')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000103'), (SELECT id_modelo FROM modelos WHERE marca = 'Renault'  AND nombre_modelo = 'Duster')),
    ((SELECT id_repuesto FROM repuestos WHERE ean = '7701234000103'), (SELECT id_modelo FROM modelos WHERE marca = 'Hyundai'  AND nombre_modelo = 'Tucson'));

-- 7. REPARACIONES ----------------------------------------------------------
-- La Toyota BKX-482 aparece dos veces: historial de intervenciones.
-- Estados: 3 EN_PROCESO, 4 TERMINADO, 3 CANCELADO (RN-08).
-- Tipos: cubre los cuatro valores de la lista cerrada (RN-09).
INSERT INTO reparaciones (fecha_reparacion, tipo_reparacion, estado_reparacion, observaciones, id_vehiculo, id_mecanico) VALUES
    ('2026-09-12', 'REPARACION_CORRECTIVA', 'TERMINADO',  'Cambio de pastillas de freno delanteras',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'BKX-482'), (SELECT id_usuario FROM usuarios WHERE gmail = 'camilo.rodriguez@gmail.com')),
    ('2026-09-28', 'MANTENIMIENTO_PREVENTIVO', 'TERMINADO', 'Cambio de aceite y filtros',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'GHT-129'), (SELECT id_usuario FROM usuarios WHERE gmail = 'diana.fuentes@gmail.com')),
    ('2026-10-02', 'REVISION',               'EN_PROCESO', 'Revisión de frenos por ruido al frenar',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'PMD-334'), (SELECT id_usuario FROM usuarios WHERE gmail = 'oscar.villalba@gmail.com')),
    ('2026-10-05', 'REPARACION_CORRECTIVA',   'EN_PROCESO', NULL,
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'LKS-660'), (SELECT id_usuario FROM usuarios WHERE gmail = 'camilo.rodriguez@gmail.com')),
    ('2026-10-08', 'MANTENIMIENTO_PREVENTIVO', 'TERMINADO', 'Servicio de los 40.000 km',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'QWZ-753'), (SELECT id_usuario FROM usuarios WHERE gmail = 'diana.fuentes@gmail.com')),
    ('2026-10-10', 'REVISION',               'TERMINADO',  'Revisión técnica previa a la revisión soat',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'NCF-018'), (SELECT id_usuario FROM usuarios WHERE gmail = 'oscar.villalba@gmail.com')),
    ('2026-10-14', 'OTRO',                   'CANCELADO',  'Cliente no asistió a la cita agendada',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'TRV-907'), (SELECT id_usuario FROM usuarios WHERE gmail = 'camilo.rodriguez@gmail.com')),
    ('2026-10-16', 'REPARACION_CORRECTIVA',   'EN_PROCESO', 'Diagnóstico de falla en el arranque',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'WSD-245'), (SELECT id_usuario FROM usuarios WHERE gmail = 'diana.fuentes@gmail.com')),
    ('2026-10-18', 'MANTENIMIENTO_PREVENTIVO', 'TERMINADO', 'Alineación y balanceo',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'RNB-826'), (SELECT id_usuario FROM usuarios WHERE gmail = 'oscar.villalba@gmail.com')),
    ('2026-10-20', 'REVISION',               'CANCELADO',  'Cancelada por el cliente',
        (SELECT id_vehiculo FROM vehiculos WHERE placa = 'BKX-482'), (SELECT id_usuario FROM usuarios WHERE gmail = 'camilo.rodriguez@gmail.com'));

COMMIT;
