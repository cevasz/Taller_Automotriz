# Taller Automotriz

Aplicación web para gestionar repuestos, vehículos y reparaciones en un taller. Proyecto académico de Desarrollo Empresarial, Ingeniería de Sistemas, USTA Tunja (2026-2).

**Java, Spring Boot, Spring Security, Thymeleaf y PostgreSQL 16.**

- El administrador gestiona modelos, vehículos, usuarios e inventario.
- El mecánico consulta inventario y registra reparaciones según sus permisos.
- Las pruebas unitarias cubren los servicios de modelos y reparaciones.

[Arranque rápido](#arranque-rápido) · [Guía de desarrollo](docs/Guia_de_desarrollo.md) · [Diagramas de secuencia](docs/Diagramas_de_secuencia.md)

## Arranque rápido

Requiere Docker y JDK 17 o superior.

```bash
git clone https://github.com/cevasz/Taller_Automotriz.git && cd Taller_Automotriz
cp .env.example .env             # y escribe tu contraseña de PostgreSQL
docker compose up -d --wait      # base de datos en el puerto 5433

for f in db/01_esquema.sql db/02_datos_iniciales.sql db/03_datos_prueba.sql; do
  docker compose exec -T postgres psql -q -U user_java -d taller_automotriz < "$f"
done

set -a; . ./.env; set +a         # la aplicación usa la misma contraseña
./mvnw spring-boot:run
```

Abre http://localhost:8080 y entra con `admin.taller@gmail.com` / `Admin123*`
(datos ficticios de prueba). `01_esquema.sql` **borra y recrea** las tablas: es solo
para la primera vez. Las secciones siguientes hacen lo mismo paso a paso con
pgAdmin 4.

## Estructura

```
Taller_automotriz/
├── docker-compose.yml        # Contenedor postgres_taller (puerto 5433)
├── db/
│   ├── 01_esquema.sql        # Tablas, llaves primarias/foráneas y CHECK
│   ├── 02_datos_iniciales.sql # Roles y usuario administrador (entregable)
│   ├── 03_datos_prueba.sql   # Datos de prueba completos
│   └── dbdiagram.dbml        # Modelo para pegar en dbdiagram.io
└── README.md
```

## Modelo de datos (7 tablas)

| Tabla | Tipo | Descripción |
|------|------|-------------|
| `roles` | Seguridad | ADMINISTRADOR y MECANICO |
| `usuarios` | Seguridad | Clave con hash BCrypt (RN-12); el mecánico es un usuario con rol MECANICO (RN-10) |
| `modelos` | Negocio | Marca + nombre únicos (RN-04); baja lógica (RN-11) |
| `vehiculos` | Negocio | Placa ABC-123 única (RN-01); color AMARILLA/BLANCA (RN-02); dueño como atributos (RN-03) |
| `repuestos` | Negocio | EAN de 13 dígitos único (RN-05); precio > 0 y stock >= 0 (RN-06) |
| `repuestos_modelos` | Intermedia N:M | Compatibilidad repuesto ↔ modelo (RN-07) |
| `reparaciones` | Negocio | Estado EN_PROCESO/TERMINADO/CANCELADO (RN-08); tipo de lista cerrada (RN-09) |

## Paso 1 · Levantar PostgreSQL con Docker

```bash
docker compose up -d   # lee TALLER_DB_PASSWORD de .env
```

Verificar que quedó sano (`(healthy)`):

```bash
docker ps --filter name=postgres_taller
```

## Paso 2 · Registrar el servidor en pgAdmin 4

1. Abrir **pgAdmin 4**.
2. Botón **Add New Server** (o clic derecho en *Servers* → *Register* → *Server...*).
3. Pestaña **General**:
   - Name: `Taller (Integrador)`
4. Pestaña **Connection**:
   - Host name/address: `localhost`
   - Port: `5433`
   - Maintenance database: `taller_automotriz`
   - Username: `user_java`
   - Password: la contraseña de PostgreSQL configurada en `TALLER_DB_PASSWORD`
5. **Save**. Si pgAdmin pide la clave al conectar, usa la del usuario de PostgreSQL.

> Queda igual que el servidor "Biblioteca (Libros)" del proyecto de la
> biblioteca, solo que en el puerto 5433.

## Paso 3 · Crear las tablas y cargar los datos (Query Tool)

Con el servidor `Taller (Integrador)` conectado:

1. Expandir **Servers → Taller (Integrador) → Databases → taller_automotriz**.
2. Clic derecho sobre **taller_automotriz** → **Query Tool**.
3. Abrir y ejecutar **en este orden** (botón *Open File* y luego F5 / *Execute*):

| Orden | Archivo | Qué hace |
|-------|---------|----------|
| 1 | `db/01_esquema.sql` | Crea las 7 tablas con sus llaves y restricciones |
| 2 | `db/02_datos_iniciales.sql` | Inserta los roles y el usuario administrador |
| 3 | `db/03_datos_prueba.sql` | Inserta datos de prueba (solo para desarrollo) |

`02_datos_iniciales.sql` se puede ejecutar varias veces sin duplicar datos
(`ON CONFLICT DO NOTHING`). `03_datos_prueba.sql` borra y recarga los datos
de prueba. `01_esquema.sql` borra y recrea las tablas.

## Paso 4 · Verificar

En el mismo Query Tool:

```sql
-- Tablas creadas
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public' ORDER BY table_name;

-- Registros por tabla
SELECT 'roles' tabla, COUNT(*) FROM roles
UNION ALL SELECT 'usuarios',    COUNT(*) FROM usuarios
UNION ALL SELECT 'modelos',     COUNT(*) FROM modelos
UNION ALL SELECT 'vehiculos',   COUNT(*) FROM vehiculos
UNION ALL SELECT 'repuestos',   COUNT(*) FROM repuestos
UNION ALL SELECT 'repuestos_modelos', COUNT(*) FROM repuestos_modelos
UNION ALL SELECT 'reparaciones',COUNT(*) FROM reparaciones;

-- Búsqueda B1: repuestos compatibles con un modelo
SELECT r.nombre, r.ean, r.precio, r.stock
FROM repuestos r
JOIN repuestos_modelos rm ON rm.id_repuesto = r.id_repuesto
JOIN modelos m            ON m.id_modelo    = rm.id_modelo
WHERE m.marca = 'Toyota' AND m.nombre_modelo = 'Corolla' AND r.estado_repuesto;

-- Búsqueda B2: modelo por placa
SELECT v.placa, v.color_placa, m.marca, m.nombre_modelo
FROM vehiculos v JOIN modelos m ON m.id_modelo = v.id_modelo
WHERE v.placa = 'BKX-482';
```

También se pueden ver las tablas en el árbol
`taller_automotriz → Schemas → public → Tables` (clic derecho → *View/Edit
Data*) y el diagrama con *ERD For Database* (clic derecho sobre la base de
datos). De ahí salen las capturas de "las tablas en PostgreSQL" que piden los
lineamientos del avance.

## Credenciales

**Base de datos** (igual en todos los proyectos de la materia):

| Dato | Valor |
|------|-------|
| Host | `localhost` |
| Puerto | `5433` |
| Base de datos | `taller_automotriz` |
| Usuario | `user_java` |
| Contraseña | Variable de entorno `TALLER_DB_PASSWORD` |

**Usuarios de prueba** (contraseñas hasheadas con BCrypt en la tabla
`usuarios`):

| Usuario (gmail) | Rol | Contraseña |
|-----------------|-----|------------|
| `admin.taller@gmail.com` | ADMINISTRADOR | `Admin123*` |
| `camilo.rodriguez@gmail.com` | MECANICO | `Mecanico123*` |
| `diana.fuentes@gmail.com` | MECANICO | `Mecanico123*` |
| `oscar.villalba@gmail.com` | MECANICO | `Mecanico123*` |

## Ejecutar Spring Boot

Abre esta carpeta en IntelliJ IDEA como proyecto Maven. Requiere un JDK 17 o
superior y el PostgreSQL inicializado con los scripts de la sección anterior.

En Bash, desde esta carpeta, lee la contraseña de la base sin escribirla en
el archivo de configuración:

```bash
read -rsp 'Contraseña de PostgreSQL: ' TALLER_DB_PASSWORD
printf '\n'
export TALLER_DB_PASSWORD
./mvnw spring-boot:run
```

Si usas Fish, ejecuta:

```fish
read --silent --export --prompt-str 'Contraseña de PostgreSQL: ' TALLER_DB_PASSWORD
and ./mvnw spring-boot:run
```

Abre http://localhost:8080. Inicia sesión con un usuario de prueba. El
administrador puede gestionar usuarios, modelos, vehículos, repuestos y
reparaciones. Los mecánicos consultan los catálogos, usan ambas búsquedas y
gestionan sus propias reparaciones. En IntelliJ, define
`TALLER_DB_PASSWORD` como variable de entorno de la configuración de
ejecución de `TallerApplication`. Si el puerto 8080 está ocupado, define
`SERVER_PORT=8081` y abre http://localhost:8081.

En una instalación nueva, exporta primero la contraseña y ejecuta
`docker compose up -d`. Al reutilizar el contenedor existente puedes
iniciarlo con `docker start postgres_taller` y usar la contraseña con la
que se inicializó su volumen.

La URL y el usuario de PostgreSQL pueden ajustarse con `TALLER_DB_URL`
y `TALLER_DB_USER`. Hibernate usa `validate` para comprobar el mapeo
con el esquema existente. Si la base ya está poblada, evita volver a ejecutar
los scripts de esquema y recarga descritos arriba.

Ejecuta las pruebas unitarias de Modelos y Reparaciones con `./mvnw test`.
Estas pruebas usan un DAO simulado y se pueden correr sin PostgreSQL.

## Diagrama para el informe (dbdiagram.io)

Los lineamientos exigen el modelo elaborado en dbdiagram.io: entrar a
https://dbdiagram.io, crear un diagrama nuevo, pegar el contenido de
`db/dbdiagram.dbml` y exportarlo como imagen.

## Reglas de negocio en la base de datos

| Regla | Restricción en la BD |
|-------|----------------------|
| RN-01 Placa | `vehiculos.placa VARCHAR(7) UNIQUE` + `CHECK (placa ~ '^[A-Z]{3}-[0-9]{3}$')` |
| RN-02 Color de placa | `CHECK (color_placa IN ('AMARILLA','BLANCA'))` |
| RN-04 Marca/modelo | `UNIQUE (marca, nombre_modelo)` |
| RN-05 EAN | `VARCHAR(13) UNIQUE` + `CHECK (ean ~ '^[0-9]{13}$')` |
| RN-06 Precio/stock | `CHECK (precio > 0)`, `CHECK (stock >= 0)` |
| RN-08 Estados reparación | `CHECK (estado_reparacion IN ('EN_PROCESO','TERMINADO','CANCELADO'))` |
| RN-09 Tipo reparación | `CHECK` con los cuatro valores de la lista cerrada |
| RN-11 Baja lógica | Columnas `estado_* BOOLEAN` (nunca `DELETE`) |
| RN-12 Contraseñas | `clave VARCHAR(60)` con hash BCrypt |

Los formularios validan los campos y los servicios aplican las reglas de negocio, como la unicidad, la asignación a mecánicos activos y el cambio de estado de las reparaciones.

## Prueba manual antes de grabar

1. Como administrador, crea, edita y da de baja un modelo, un vehículo y un
   repuesto. Al guardar el repuesto, selecciona varios modelos. Comprueba que
   aparezcan en el detalle.
2. Busca el modelo por placa con `bkx-482` y los repuestos compatibles con
   Toyota Corolla. Prueba también una placa como `ZZZ-999` si no está registrada.
3. Crea una reparación para un vehículo activo y asigna un mecánico. Comprueba
   que empieza en `EN_PROCESO` y cámbiala a `TERMINADO`.
4. Entra como mecánico. Comprueba que ve sus reparaciones y que el acceso
   directo a `/usuarios` devuelve 403.
5. Contrae la barra lateral en Modelos y abre Repuestos. Verifica que el menú
   conserve la preferencia. Puedes expandirlo con el mismo botón.
6. En Repuestos, usa **Editar inventario**. Comprueba la validación con precio
   cero o stock negativo, guarda valores válidos y verifica el resultado.
   Prueba también **Cancelar**.
7. Pulsa **Dar de baja** o **Cancelar reparación**. Comprueba que **Cancelar**
   cierra el modal y conserva el estado, y que **Confirmar** aplica la acción.

Las cuentas de la tabla anterior son datos de prueba para una instancia local.

La [guía de desarrollo](docs/Guia_de_desarrollo.md) recorre el código por capa.
