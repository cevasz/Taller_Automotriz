# Diagramas de secuencia del Taller

## RF-01 Inicio de sesión

```mermaid
sequenceDiagram
    participant P0 as Navegador
    participant P1 as Filtro de login
    participant P2 as Proveedor BCrypt
    participant P3 as JdbcDaoImpl
    participant P4 as PostgreSQL
    P0->>P1: POST /login
    activate P1
    deactivate P1
    P1->>P2: Autenticar con BCrypt
    activate P2
    deactivate P2
    P2->>P3: loadUserByUsername(correo)
    activate P3
    deactivate P3
    P3->>P4: Consultar usuarios y roles
    activate P4
    deactivate P4
    P4->>P3: Hash, estado y rol
    activate P3
    deactivate P3
    P3->>P2: Datos de la cuenta
    activate P2
    deactivate P2
    alt Cuenta activa y clave válida
    P1->>P0: Redirigir a /modelos
    activate P0
    deactivate P0
    else Credenciales incorrectas
    P1->>P0: Redirigir a /login?error
    activate P0
    deactivate P0
    end
```

## RF-06 Registrar un vehículo

```mermaid
sequenceDiagram
    participant P0 as Navegador
    participant P1 as Controlador
    participant P2 as Servicio
    participant P3 as DAO
    participant P4 as PostgreSQL
    P0->>P1: POST /vehiculos
    activate P1
    deactivate P1
    P1->>P2: VehiculoService.crear(datos)
    activate P2
    deactivate P2
    P2->>P2: Normalizar y validar la placa
    activate P2
    deactivate P2
    alt Placa con formato válido
    P2->>P3: existsByPlaca(placa)
    activate P3
    deactivate P3
    P3->>P4: Consultar placa y modelo
    activate P4
    deactivate P4
    P2->>P3: saveAndFlush si la placa es única
    activate P3
    deactivate P3
    P3->>P4: INSERT vehiculos
    activate P4
    deactivate P4
    P1->>P0: Redirigir a /vehiculos
    activate P0
    deactivate P0
    else Placa inválida o duplicada
    P1->>P0: Formulario con error en placa
    activate P0
    deactivate P0
    end
```

## RF-11 Registrar un repuesto

```mermaid
sequenceDiagram
    participant P0 as Navegador
    participant P1 as Controlador
    participant P2 as Servicio
    participant P3 as DAO
    participant P4 as PostgreSQL
    P0->>P1: POST /repuestos
    activate P1
    deactivate P1
    P1->>P1: Validar EAN, precio, stock y modelos
    activate P1
    deactivate P1
    alt Datos válidos y EAN único
    P1->>P2: RepuestoService.crear(datos)
    activate P2
    deactivate P2
    P2->>P3: existsByEan y consultar modelos
    activate P3
    deactivate P3
    P3->>P4: Consultar repuestos y modelos
    activate P4
    deactivate P4
    P2->>P3: saveAndFlush(repuesto)
    activate P3
    deactivate P3
    P3->>P4: INSERT repuestos y repuestos_modelos
    activate P4
    deactivate P4
    P1->>P0: Redirigir a /repuestos
    activate P0
    deactivate P0
    else EAN duplicado o datos inválidos
    P1->>P0: Formulario con errores por campo
    activate P0
    deactivate P0
    end
```

## RF-16 Registrar una reparación

```mermaid
sequenceDiagram
    participant P0 as Navegador
    participant P1 as Controlador
    participant P2 as Servicio
    participant P3 as DAO
    participant P4 as PostgreSQL
    P0->>P1: POST /reparaciones
    activate P1
    deactivate P1
    P1->>P2: ReparacionService.crear(datos, correo)
    activate P2
    deactivate P2
    P2->>P3: Identificar cuenta, vehículo y mecánico
    activate P3
    deactivate P3
    P3->>P4: Consultar usuarios, roles y vehiculos
    activate P4
    deactivate P4
    P4->>P3: Roles y estados
    activate P3
    deactivate P3
    alt Vehículo y mecánico activos
    P2->>P3: save con EN_PROCESO
    activate P3
    deactivate P3
    P3->>P4: INSERT reparaciones
    activate P4
    deactivate P4
    P1->>P0: Redirigir a /reparaciones
    activate P0
    deactivate P0
    else Vehículo o responsable inválido
    P1->>P0: Formulario con error
    activate P0
    deactivate P0
    end
```

## RF-23 Buscar repuestos compatibles

```mermaid
sequenceDiagram
    participant P0 as Navegador
    participant P1 as Controlador
    participant P2 as Servicio
    participant P3 as DAO
    participant P4 as PostgreSQL
    P0->>P1: GET /repuestos/buscar?modeloId=…
    activate P1
    deactivate P1
    P1->>P2: RepuestoService.buscarCompatibles(ID)
    activate P2
    deactivate P2
    P2->>P3: Consultar compatibles activos
    activate P3
    deactivate P3
    P3->>P4: Unir repuestos y repuestos_modelos
    activate P4
    deactivate P4
    P4->>P3: Repuestos compatibles
    activate P3
    deactivate P3
    P3->>P2: Lista de repuestos
    activate P2
    deactivate P2
    alt Lista con registros
    P1->>P0: Vista con nombre, EAN, precio y stock
    activate P0
    deactivate P0
    else Lista vacía
    P1->>P0: Vista sin repuestos compatibles
    activate P0
    deactivate P0
    end
```

## RF-24 Buscar modelo por placa

```mermaid
sequenceDiagram
    participant P0 as Navegador
    participant P1 as Controlador
    participant P2 as Servicio
    participant P3 as DAO
    participant P4 as PostgreSQL
    P0->>P1: GET /vehiculos/buscar?placa=…
    activate P1
    deactivate P1
    P1->>P2: VehiculoService.buscarPorPlaca(placa)
    activate P2
    deactivate P2
    P2->>P2: Normalizar y validar antes de consultar
    activate P2
    deactivate P2
    alt Formato válido y placa registrada
    P2->>P3: findByPlaca(placa)
    activate P3
    deactivate P3
    P3->>P4: Buscar el vehículo y su modelo
    activate P4
    deactivate P4
    P4->>P3: Vehículo o vacío
    activate P3
    deactivate P3
    P1->>P0: Vista con modelo, marca y color
    activate P0
    deactivate P0
    else Formato inválido o placa no registrada
    P1->>P0: Vista con el mensaje correspondiente
    activate P0
    deactivate P0
    end
```

## RF-27 Confirmar una baja o cancelación

```mermaid
sequenceDiagram
    actor Usuario
    participant Vista as Modal del Taller
    participant App as Controlador y servicio
    participant BD as PostgreSQL
    Usuario->>Vista: Pulsa Dar de baja o Cancelar reparación
    Vista-->>Usuario: Muestra Confirmar y Cancelar
    alt Cancela o pulsa Esc
        Vista-->>Usuario: Cierra el modal
    else Confirma
        Vista->>App: Envía el formulario original con CSRF
        App->>App: Verifica permisos y reglas de negocio
        App->>BD: Guarda el cambio de estado
        App-->>Usuario: Redirige y muestra el resultado
    end
```

## RF-28 Contraer o expandir la barra lateral

```mermaid
sequenceDiagram
    actor Usuario
    participant Vista as Barra lateral
    participant Preferencia as Almacenamiento del navegador
    Usuario->>Vista: Pulsa Contraer menú
    Vista->>Preferencia: Guarda la preferencia
    Vista-->>Usuario: Muestra solo iconos
    Usuario->>Vista: Navega a otro módulo
    Vista->>Preferencia: Lee la preferencia guardada
    Vista-->>Usuario: Conserva el menú contraído
```

## RF-29 Editar precio y stock desde el listado

```mermaid
sequenceDiagram
    actor Admin as Administrador
    participant Vista as Listado de repuestos
    participant App as Controlador y servicio
    participant BD as PostgreSQL
    Admin->>Vista: Pulsa Editar inventario
    Vista-->>Admin: Muestra precio, stock, Guardar y Cancelar en la fila
    alt Cancela
        Vista-->>Admin: Vuelve a la fila de consulta
    else Guarda
        Vista->>App: Envía precio y stock
        alt Valores inválidos
            App-->>Vista: Devuelve la fila y los errores por campo
        else Valores válidos
            App->>BD: Actualiza precio y stock del repuesto
            App-->>Vista: Redirige al listado con confirmación
        end
    end
```
