-- =====================================================================
-- Script 02: DATOS INICIALES (roles y usuario administrador)
-- Entregable obligatorio de los lineamientos:
--   "scripts de base de datos: esquema y datos iniciales, incluido el
--    usuario administrador".
--
-- Se puede ejecutar varias veces: no duplica datos (ON CONFLICT DO NOTHING).
--
-- Contraseñas (hash BCrypt, compatibles con BCryptPasswordEncoder):
--   admin.taller@gmail.com -> Admin123*
-- =====================================================================

BEGIN;

-- 1. ROLES (sección 3.2 de los lineamientos) ----------------------------
INSERT INTO roles (nombre_rol) VALUES
    ('ADMINISTRADOR'),
    ('MECANICO')
ON CONFLICT (nombre_rol) DO NOTHING;

-- 2. USUARIO ADMINISTRADOR precargado (sección 3.1) ---------------------
-- No existe autorregistro: el administrador es quien crea los demás
-- usuarios desde la aplicación.
INSERT INTO usuarios (nombres, apellido, telefono, gmail, clave, estado_usuario, id_rol) VALUES
    ('Admin', 'Taller', '3000000000', 'admin.taller@gmail.com',
     '$2a$10$Y2MJDqEbnryxolJduBlu8.j1gVfDKno43Vib3JGDoTX1JcQhF7loa', TRUE,
     (SELECT id_rol FROM roles WHERE nombre_rol = 'ADMINISTRADOR'))
ON CONFLICT (gmail) DO NOTHING;

COMMIT;
