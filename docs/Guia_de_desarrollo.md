# Guía de desarrollo del Taller Automotriz

El Taller conserva el flujo de Libros. Abre `src/main/java/com/usta/taller` en IntelliJ y sigue una acción desde la URL hasta PostgreSQL. Por ejemplo, **Repuestos → Nuevo repuesto → Guardar** atraviesa estas piezas:

1. Thymeleaf muestra `templates/repuestos/formulario.html`, con los modelos que entregó el controlador.
2. El navegador envía `POST /repuestos`. Spring convierte los campos en un `RepuestoForm`.
3. `RepuestoController.crear` recibe el resultado de validación. Si hay errores, devuelve la misma vista.
4. `RepuestoServiceImp.crear` comprueba el EAN y resuelve los identificadores de los modelos. El servicio abre una transacción de escritura.
5. `RepuestoDao.saveAndFlush` entrega la entidad a Hibernate. PostgreSQL registra el repuesto y sus enlaces en `repuestos_modelos`.
6. El controlador guarda un mensaje temporal y redirige a `GET /repuestos`. Recargar el listado repite la consulta y evita enviar otra vez el formulario.

## Entrada, configuración y seguridad

| Método | Responsabilidad |
|---|---|
| `TallerApplication.main(args)` | Llama a `SpringApplication.run`. Spring arranca Tomcat, descubre los componentes del paquete y configura la conexión. |
| `InicioController.inicio()` | Redirige de la raíz a `/modelos`. |
| `InicioController.login()` | Devuelve el HTML de inicio de sesión. Spring Security procesa el POST de ese formulario. |
| `SecurityConfig.usuariosDelTaller(dataSource)` | Configura dos consultas de login. Una obtiene el correo, el hash y el estado. La otra obtiene el rol. Los signos `?` son parámetros del driver, que mantiene separado el valor de la instrucción SQL. |
| `passwordEncoder()` | Registra BCrypt. En el registro genera un hash con sal y al iniciar sesión compara la contraseña ingresada con el hash. |
| `seguridad(http, usuarios)` | Define qué URLs puede usar cada rol, dónde está el login y a dónde lleva el cierre de sesión. Conserva la protección CSRF para las solicitudes de escritura. |
| `accesoVigente(usuarios, roles)` | Crea una regla que verifica el rol de la sesión y que la cuenta conserve ese rol y siga activa en PostgreSQL. Un cambio de rol obliga a iniciar sesión otra vez para renovar los permisos. |

`application.properties` selecciona PostgreSQL y lee la contraseña de `TALLER_DB_PASSWORD`. `ddl-auto=validate` pide a Hibernate validar el mapeo con las tablas creadas por SQL. `open-in-view=false` cierra el contexto de persistencia antes de renderizar. Cuando la vista requiere una colección, el DAO la carga dentro de la consulta correspondiente.

## Controladores MVC y formularios

| Métodos | Uso |
|---|---|
| `listar`, `consultar` | Responden a GET. Pasan una colección o un registro a la vista con `Model.addAttribute`. En reparaciones también pasan la identidad de la sesión al servicio. |
| `nuevo`, `editar` | Abren el formulario. Editar carga el registro existente y usa `desde(entidad)` cuando hay un formulario separado. |
| `crear`, `actualizar` | Atienden el POST. Leen `BindingResult`, llaman al servicio y ubican los errores de negocio junto al campo con `rejectValue`. |
| `darDeBaja`, `cambiarEstado` | Reciben el identificador de la URL. Invocan al servicio y redirigen con un mensaje temporal. |
| `buscar` | Vehículos recibe una placa. Repuestos recibe el ID del modelo. Ambos muestran el resultado o un mensaje que explica por qué está vacío. |
| `formulario` | Prepara atributos que el HTML necesita, como las opciones del select y el ID que distingue creación de edición. En cada error vuelve a cargar las opciones. |
| `camposEditables`, `configurarFormulario` | Modelos limita qué propiedades se pueden rellenar desde HTTP. Los formularios `record` usan el constructor mediante enlace declarativo. |
| `esAdmin` | Pasa a la vista si el usuario puede ver botones de administración. La autorización real corre en el servidor. |
| `modeloAusente`, `vehiculoAusente`, `repuestoAusente`, `registroAusente` | Capturan un registro inexistente y vuelven al listado con un mensaje. |

Un **record** agrupa datos y genera sus accesores, por ejemplo `datos.placa()`. Los métodos estáticos `desde` proyectan la entidad al formulario de edición. Un formulario de Repuestos contiene IDs y la entidad contiene objetos `ModeloEntity`. `UsuarioForm.desde` inicializa la contraseña vacía. El HTML usa un campo de contraseña vacío incluso al devolver errores.

## Servicios y reglas por módulo

Cada interfaz `*Service` define el contrato y cada clase `*ServiceImp` contiene su implementación. Spring inyecta las dependencias por constructor. Una variable `private final` conserva esa dependencia durante la vida del componente.

### Modelos

- `listar` ordena por marca y nombre. `consultar` exige que exista el ID.
- `crear` prepara una entidad activa y comprueba la combinación marca y nombre. `actualizar` carga el registro, lo excluye de la comprobación de duplicados y conserva su estado.
- `copiarDatos` recorta el espacio sobrante. `guardar` ejecuta la escritura y traduce el error SQL de unicidad si otra solicitud acaba de registrar la misma combinación.
- `darDeBaja` pasa el indicador a falso. Los vehículos pueden conservar la referencia al modelo.

### Vehículos

- `listar` ordena por placa. `consultar` busca por ID con el modelo asociado. `buscarPorPlaca` valida el formato antes de invocar al DAO.
- `validarPlaca` aplica `strip`, convierte a mayúsculas y verifica `[A-Z]{3}-[0-9]{3}`. La excepción `PlacaInvalida` permite mostrar el mensaje en pantalla.
- `crear` y `actualizar` comprueban la unicidad. Actualizar excluye el ID actual. `guardar` resuelve el modelo, copia los datos del dueño y traduce la restricción única de placas.
- `darDeBaja` deja el vehículo inactivo. Las reparaciones ya registradas quedan asociadas al mismo ID.

### Repuestos

- `listar` ordena por nombre. `consultar` trae compatibilidades para el detalle o la edición.
- `buscarCompatibles` verifica el ID del modelo y pide repuestos activos asociados a ese modelo.
- `crear` y `actualizar` comprueban el EAN. `guardar` elimina duplicados de la selección, resuelve cada ID y modifica los enlaces de compatibilidad. El DAO y PostgreSQL preservan la unicidad aun si hay solicitudes simultáneas.
- `darDeBaja` excluye el registro de la búsqueda de compatibles conservando el historial. El EAN es texto para preservar ceros iniciales y el precio es `BigDecimal` para conservar decimales.

### Reparaciones

- `identificar` obtiene de PostgreSQL la cuenta de la sesión y exige que esté activa. `esAdmin` distingue sus permisos. `verificarAcceso` comprueba propiedad cuando actúa un mecánico.
- `listar` devuelve todas las reparaciones al administrador y solo las propias al mecánico. `listarMecanicos` selecciona cuentas activas con rol MECANICO. `consultar` valida el acceso al registro puntual.
- `crear` guarda una entidad nueva con estado inicial EN_PROCESO. `aplicarDatos` valida que el vehículo esté activo. El mecánico autenticado queda como responsable de su propia reparación. Para administrador, `consultarMecanico` verifica el responsable elegido.
- `actualizar` bloquea el registro durante la edición. `cambiarEstado` usa el mismo bloqueo y permite pasar de EN_PROCESO a TERMINADO o CANCELADO. `reparacionAusente` construye el error cuando el ID no existe.

### Usuarios

- `listar` ordena por apellido y nombres. `listarRoles` alimenta el select. `consultar` carga la cuenta por ID.
- `crear` pide una contraseña inicial. `actualizar` permite conservarla dejando el campo vacío y protege el rol y correo de la sesión actual. Ambos revisan si el correo ya existe.
- `consultarRol` valida la selección. `normalizarCorreo` recorta y pasa a minúsculas. `guardar` genera el hash si hay clave nueva, comprueba el límite en bytes de BCrypt y guarda la cuenta.
- `darDeBaja` desactiva otra cuenta sin eliminar las reparaciones que tiene asociadas. `correoDuplicado` y `usuarioAusente` crean los errores que entiende el controlador.

## Métodos del DAO y de las entidades

- `findById` y `save` vienen de `JpaRepository`. `findById` retorna `Optional` porque el registro puede faltar. `saveAndFlush` adelanta la escritura SQL para que el servicio pueda traducir una violación de unicidad en ese mismo método. La confirmación de la transacción ocurre al salir del servicio.
- Los nombres como `findAllByOrderByFechaDescIdDesc` construyen consultas. `existsByMarcaAndNombreAndIdNot` pregunta si existe otro registro con la combinación. El guion bajo de `findByActivoTrueAndModelos_IdOrderByNombreAsc` señala el salto de `modelos` a su `id`.
- Los DAO de Usuarios y Reparaciones usan `buscarParaModificar` para bloquear la fila durante una escritura. `findByGmail` identifica la sesión y `findByActivoTrueAndRol_NombreOrderByApellidoAscNombresAsc` lista mecánicos activos.
- En las entidades, `get...` o `is...` exponen datos a la aplicación y a Thymeleaf. `actualizarDatos` cambia los campos editables. `setNombre` y `setMarca` cumplen esa función para Modelos. `darDeBaja` y `cambiarEstado` cambian el estado en memoria. Hibernate detecta esos cambios en la entidad administrada y emite el UPDATE al confirmar la transacción.
- `UsuarioEntity.actualizarClave` recibe el hash generado por el servicio. Los constructores de excepciones establecen un mensaje y `CampoInvalidoException.getCampo` permite señalar el campo concreto del formulario.

## Todas las anotaciones usadas

Una **anotación** añade metadatos. El compilador, Spring, Hibernate o JUnit interpretan esos datos según la anotación.

| Anotación | Quién la usa y para qué |
|---|---|
| `@Override` | Java comprueba que el método implementa una interfaz o sobrescribe un método heredado. Si escribes mal el nombre o los parámetros, el compilador avisa. |
| `@SpringBootApplication` | Spring Boot activa la autoconfiguración y busca componentes desde el paquete de la clase principal hacia abajo. |
| `@Configuration`, `@Bean` | Spring interpreta la clase como configuración y registra como dependencias los objetos que retornan sus métodos anotados. |
| `@Controller` | Registra la clase que atiende solicitudes web MVC. Un `String` devuelto normalmente es el nombre de una vista. |
| `@Service`, `@Repository` | Registran componentes administrados por Spring. `@Service` identifica la capa de negocio y `@Repository` la capa de acceso a datos. Las interfaces JPA se descubren por `JpaRepository`. |
| `@Transactional` | Abre o reutiliza una transacción al entrar desde el componente gestionado por Spring. `readOnly=true` indica lectura. |
| `@RequestMapping`, `@GetMapping`, `@PostMapping` | Relacionan una URL y un método HTTP con un método Java. Por ejemplo, `@PostMapping("/{id}/estado")` atiende el cambio de estado. |
| `@PathVariable`, `@RequestParam` | Leen un valor de la ruta, como `/vehiculos/7`, o un parámetro, como `?placa=ABC-123`. |
| `@ModelAttribute` | En un parámetro, enlaza el formulario. En un método como `esAdmin`, agrega un atributo a las vistas del controlador. |
| `@InitBinder` | Personaliza el objeto que convierte parámetros HTTP en datos del formulario. |
| `@ExceptionHandler` | Indica a Spring qué método invocar si el controlador lanza una excepción concreta. |
| `@Valid` | Pide validar el formulario recibido. `BindingResult` reúne los errores para devolverlos en el HTML. |
| `@NotNull`, `@NotBlank`, `@NotEmpty` | Exigen un valor, texto con contenido o una colección con elementos, respectivamente. |
| `@Size`, `@Email`, `@Pattern` | Comprueban longitud, formato de correo o coincidencia con una expresión regular. |
| `@Positive`, `@PositiveOrZero`, `@Digits` | Valida que el precio sea mayor que cero, que el stock admita cero y que el precio quepa en la precisión y escala de la tabla. |
| `@DateTimeFormat` | Indica cómo convertir una fecha HTTP, por ejemplo `2026-11-23`, en `LocalDate` y cómo mostrarla en el formulario. |
| `@Entity`, `@Table`, `@Column` | JPA identifica una clase persistente, su tabla y la columna de un campo. |
| `@Id`, `@GeneratedValue` | Marcan la clave primaria y delegan la generación del identificador a PostgreSQL con `IDENTITY`. |
| `@Enumerated(EnumType.STRING)` | Guarda el nombre del enum, como `TERMINADO`. Los valores coinciden con las restricciones SQL. |
| `@ManyToOne`, `@JoinColumn` | Varias filas pueden apuntar a una misma fila de otra tabla. `@JoinColumn(name = "id_modelo")` indica cuál es la clave foránea. |
| `@ManyToMany`, `@JoinTable` | Mapean una relación en ambos sentidos mediante una tabla puente. La entidad Repuesto administra los enlaces a Modelos. |
| `@EntityGraph` | Solicita cargar relaciones para un método de repositorio. En `RepuestoDao.findById` carga `modelos` antes de cerrar la transacción, para que el detalle y el formulario puedan leerlos. |
| `@Query`, `@Lock` | `@Query` declara una consulta JPQL con nombres de clases y campos. `@Lock(PESSIMISTIC_WRITE)` bloquea el registro hasta que termine la transacción. |
| `@DynamicUpdate` | Hibernate genera un UPDATE con las columnas que cambiaron. Por ejemplo, editar la descripción de un repuesto evita reescribir el estado. |
| `@Test`, `@BeforeEach` | JUnit descubre una prueba y ejecuta la preparación correspondiente antes de cada caso. Mockito simula el DAO para probar las decisiones del servicio. |

## Cómo recorrerlo con el depurador

1. Pon un punto de interrupción en `ReparacionController.crear` y otro en `ReparacionServiceImp.aplicarDatos`.
2. Ejecuta `TallerApplication` en modo Debug con la contraseña de PostgreSQL configurada. Registra una reparación.
3. Observa `datos.vehiculoId()` y `sesion.getName()` en el controlador. Luego sigue el resultado del DAO al resolver el vehículo y el mecánico.
4. Vuelve al navegador, abre el detalle y cambia el estado. Sigue `cambiarEstado` para ver por qué un segundo cambio se rechaza.
