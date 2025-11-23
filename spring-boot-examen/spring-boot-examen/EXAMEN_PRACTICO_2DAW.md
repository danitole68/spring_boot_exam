# 📋 Examen Práctico 2DAW - API REST Gestión de Proyectos

**Duración**: 3 horas | **Herramientas**: IntelliJ IDEA, Postman, Docker, Maven

---

## 🎯 Objetivo

Desarrollar una API REST con Spring Boot para gestionar desarrolladores, proyectos y tareas. Arquitectura en capas: Entidades → Repositorios → Servicios → Controladores.

---

## 📊 ENTIDADES JPA

### Diagrama de Relaciones

```
Desarrollador (1) ──── (N) Proyecto
    │                           │
    │                           │
    └───────────── (N) Tarea ───┘
```

### 1️⃣ Desarrollador
**Tabla:** `desarrolladores`

**Propiedades:**
- `id` (Long, PK autogenerado)
- `nombre` (String, obligatorio, max 50)
- `apellido` (String, obligatorio, max 50)
- `email` (String, obligatorio, único, max 100)
- `especialidad` (String, obligatorio, max 50)
- `nivelExperiencia` (String, obligatorio, max 20)
- `salarioMensual` (BigDecimal, obligatorio, precisión 10, escala 2)
- `fechaContratacion` (LocalDate, obligatorio)
- `activo` (Boolean, obligatorio, default true)
- `fechaCreacion` (LocalDateTime, autogenerado)

**Relaciones:**
- OneToMany: `proyectosLiderados` (mappedBy="desarrolladorLider")
- OneToMany: `tareasAsignadas` (mappedBy="desarrolladorAsignado")

### 2️⃣ Proyecto
**Tabla:** `proyectos`

**Propiedades:**
- `id` (Long, PK autogenerado)
- `nombre` (String, obligatorio, único, max 100)
- `codigo` (String, obligatorio, único, max 20)
- `descripcion` (String, opcional, max 500)
- `cliente` (String, obligatorio, max 100)
- `presupuesto` (BigDecimal, obligatorio, precisión 10, escala 2)
- `fechaInicio` (LocalDate, obligatorio)
- `fechaFinEstimada` (LocalDate, obligatorio)
- `estado` (String, obligatorio, max 30)
- `desarrolladorLider` (ManyToOne, obligatorio, LAZY, columna "desarrollador_lider_id")
- `tecnologias` (String, obligatorio, max 500)
- `activo` (Boolean, obligatorio, default true)
- `fechaCreacion` (LocalDateTime, autogenerado)
- `fechaActualizacion` (LocalDateTime, autogenerado en UPDATE)

**Relaciones:**
- ManyToOne: `desarrolladorLider`
- OneToMany: `tareas` (mappedBy="proyecto")

### 3️⃣ Tarea
**Tabla:** `tareas`

**Propiedades:**
- `id` (Long, PK autogenerado)
- `proyecto` (ManyToOne, obligatorio, LAZY, columna "proyecto_id")
- `desarrolladorAsignado` (ManyToOne, obligatorio, LAZY, columna "desarrollador_asignado_id")
- `titulo` (String, obligatorio, max 200)
- `descripcion` (String, opcional, max 1000)
- `prioridad` (String, obligatorio, max 20)
- `estado` (String, obligatorio, max 20)
- `horasEstimadas` (Integer, obligatorio)
- `horasReales` (Integer, opcional)
- `fechaAsignacion` (LocalDateTime, autogenerado)
- `fechaLimite` (LocalDate, obligatorio)
- `fechaCompletada` (LocalDateTime, opcional)
- `fechaActualizacion` (LocalDateTime, autogenerado en UPDATE)

**Relaciones:**
- ManyToOne: `proyecto`
- ManyToOne: `desarrolladorAsignado`

---

## 📦 DTOs

### DesarrolladorDTO
**Propiedades:** id, nombre, apellido, email, especialidad, nivelExperiencia, salarioMensual, fechaContratacion, activo, fechaCreacion

### DesarrolladorCreateUpdateDTO
**Propiedades con validaciones:**
- nombre: obligatorio, tamaño entre 3 y 50 caracteres
- apellido: obligatorio, tamaño entre 3 y 50 caracteres
- email: obligatorio, formato de email válido
- especialidad: obligatorio
- nivelExperiencia: obligatorio
- salarioMensual: obligatorio, mínimo 800.00, máximo 15000.00
- fechaContratacion: obligatorio, fecha pasada o presente

### ProyectoDTO
**Propiedades:** id, nombre, codigo, descripcion, cliente, presupuesto, fechaInicio, fechaFinEstimada, estado, desarrolladorLider (DesarrolladorDTO), tecnologias, activo, fechaCreacion, fechaActualizacion

### ProyectoCreateUpdateDTO
**Propiedades con validaciones:**
- nombre: obligatorio, tamaño entre 5 y 100 caracteres
- codigo: obligatorio, patrón PRJ-XXXX-XXX (donde X son dígitos)
- descripcion: opcional, máximo 500 caracteres
- cliente: obligatorio, tamaño entre 3 y 100 caracteres
- presupuesto: obligatorio, mínimo 1000.00, máximo 500000.00
- fechaInicio: obligatorio
- fechaFinEstimada: obligatorio
- desarrolladorLiderId: obligatorio
- tecnologias: obligatorio

### TareaDTO
**Propiedades:** id, proyecto (ProyectoDTO simplificado), desarrolladorAsignado (DesarrolladorDTO simplificado), titulo, descripcion, prioridad, estado, horasEstimadas, horasReales, fechaAsignacion, fechaLimite, fechaCompletada, fechaActualizacion

### TareaCreateDTO
**Propiedades con validaciones:**
- proyectoId: obligatorio
- desarrolladorAsignadoId: obligatorio
- titulo: obligatorio, tamaño entre 10 y 200 caracteres
- descripcion: opcional, máximo 1000 caracteres
- prioridad: obligatorio
- horasEstimadas: obligatorio, mínimo 1, máximo 200
- fechaLimite: obligatorio, fecha futura

### TareaUpdateDTO
**Propiedades opcionales con validaciones:**
- titulo: opcional, tamaño entre 10 y 200 caracteres
- descripcion: opcional, máximo 1000 caracteres
- prioridad: opcional, sin validación específica
- estado: opcional, sin validación específica
- horasReales: opcional, mínimo 0
- fechaLimite: opcional, fecha futura

---

## 🔄 MAPPERS

### DesarrolladorService
- `convertirADTO(Desarrollador desarrollador)`: Crea un DesarrolladorDTO y asigna todos los campos simples (id, nombre, apellido, email, especialidad, nivelExperiencia, salarioMensual, fechaContratacion, activo, fechaCreacion) directamente desde la entidad.

### ProyectoService
- `convertirADTO(Proyecto proyecto)`: Crea un ProyectoDTO y asigna los campos simples (id, nombre, codigo, descripcion, cliente, presupuesto, fechaInicio, fechaFinEstimada, estado, tecnologias, activo, fechaCreacion, fechaActualizacion). Para desarrolladorLider, llama a desarrolladorService.convertirADTO(proyecto.getDesarrolladorLider()) para obtener un DesarrolladorDTO simplificado (solo id, nombre, apellido, email, especialidad, nivelExperiencia).

### TareaService
- `convertirADTO(Tarea tarea)`: Crea un TareaDTO y asigna los campos simples (id, titulo, descripcion, prioridad, estado, horasEstimadas, horasReales, fechaAsignacion, fechaLimite, fechaCompletada, fechaActualizacion). Para proyecto, crea un ProyectoDTO simplificado con id, nombre, codigo. Para desarrolladorAsignado, crea un DesarrolladorDTO simplificado con id, nombre, apellido, email.

---

## 📚 REPOSITORIOS

### DesarrolladorRepository
**Métodos:**
- `findByEmail(String email)`: Busca un desarrollador por su email único. Retorna Optional<Desarrollador>.
- `findByActivoTrue()`: Retorna una lista de todos los desarrolladores activos (activo = true).
- `findByEspecialidad(String especialidad)`: Retorna una lista de desarrolladores filtrados por especialidad.
- `findByNivelExperiencia(String nivel)`: Retorna una lista de desarrolladores filtrados por nivel de experiencia.
- `existsByEmail(String email)`: Verifica si existe un desarrollador con el email dado. Retorna boolean.

### ProyectoRepository
**Métodos:**
- `findByCodigo(String codigo)`: Busca un proyecto por su código único. Retorna Optional<Proyecto>.
- `findByActivoTrue()`: Retorna una lista de todos los proyectos activos (activo = true).
- `findByEstado(String estado)`: Retorna una lista de proyectos filtrados por estado.
- `findByDesarrolladorLiderId(Long id)`: Retorna una lista de proyectos liderados por el desarrollador con el ID dado.
- `existsByCodigo(String codigo)`: Verifica si existe un proyecto con el código dado. Retorna boolean.
- `existsByNombre(String nombre)`: Verifica si existe un proyecto con el nombre dado. Retorna boolean.

### TareaRepository
**Métodos:**
- `findByProyectoId(Long proyectoId)`: Retorna una lista de tareas asociadas al proyecto con el ID dado.
- `findByDesarrolladorAsignadoId(Long desarrolladorId)`: Retorna una lista de tareas asignadas al desarrollador con el ID dado.
- `findByEstado(String estado)`: Retorna una lista de tareas filtradas por estado.
- `findByPrioridad(String prioridad)`: Retorna una lista de tareas filtradas por prioridad.
- `findByProyectoIdAndEstado(Long proyectoId, String estado)`: Retorna una lista de tareas del proyecto dado y con el estado especificado.
---

## 🔧 SERVICIOS

### DesarrolladorService
**Anotaciones:** @Service, @RequiredArgsConstructor, @Transactional

**Métodos GET:**
- `obtenerPorId(Long id)`
- `obtenerTodos()`
- `obtenerActivos()`
- `obtenerPorEspecialidad(String especialidad)`

**Métodos CUD:**
- `crear(DesarrolladorCreateUpdateDTO dto)`
- `actualizar(Long id, DesarrolladorCreateUpdateDTO dto)`
- `eliminar(Long id)`

**Métodos auxiliares:**
- `validarEmailUnico(String email, Long idExcluido)`
- `esSeniorOLead(Long desarrolladorId)`

### ProyectoService
**Anotaciones:** @Service, @RequiredArgsConstructor, @Transactional

**Métodos GET:**
- `obtenerPorId(Long id)`
- `obtenerTodos()`
- `obtenerActivos()`
- `obtenerPorEstado(String estado)`
- `obtenerPorLider(Long desarrolladorId)`

**Métodos CUD:**
- `crear(ProyectoCreateUpdateDTO dto)`
- `actualizar(Long id, ProyectoCreateUpdateDTO dto)`
- `eliminar(Long id)`

**Métodos auxiliares:**
- `validarCodigoUnico(String codigo, Long idExcluido)`
- `validarNombreUnico(String nombre, Long idExcluido)`
- `validarLiderValido(Long desarrolladorId)`
- `validarFechas(LocalDate inicio, LocalDate fin)`

### TareaService
**Anotaciones:** @Service, @RequiredArgsConstructor, @Transactional

**Métodos GET:**
- `obtenerPorId(Long id)`
- `obtenerTodas()`
- `obtenerPorProyecto(Long proyectoId)`
- `obtenerPorDesarrollador(Long desarrolladorId)`
- `obtenerPorEstado(String estado)`

**Métodos CUD:**
- `crear(TareaCreateDTO dto)`
- `actualizar(Long id, TareaUpdateDTO dto)`
- `eliminar(Long id)`

**Métodos auxiliares:**
- `validarProyectoDisponible(Long proyectoId)`
- `validarDesarrolladorDisponible(Long desarrolladorId)`
- `completarTarea(Long tareaId)`

---

## 🚀 CONTROLADORES

### DesarrolladorController
**Base:** `/api/desarrolladores`

**Endpoints:**
- `GET /{id}` → obtenerPorId(id) → 200 OK
- `GET /` → obtenerTodos() → 200 OK
- `GET /activos` → obtenerActivos() → 200 OK
- `GET /especialidad/{especialidad}` → obtenerPorEspecialidad(especialidad) → 200 OK
- `POST /` → crear(dto) → 201 CREATED
- `PUT /{id}` → actualizar(id, dto) → 200 OK
- `DELETE /{id}` → eliminar(id) → 204 NO CONTENT

### ProyectoController
**Base:** `/api/proyectos`

**Endpoints:**
- `GET /{id}` → obtenerPorId(id) → 200 OK
- `GET /` → obtenerTodos() → 200 OK
- `GET /activos` → obtenerActivos() → 200 OK
- `GET /estado/{estado}` → obtenerPorEstado(estado) → 200 OK
- `GET /lider/{desarrolladorId}` → obtenerPorLider(desarrolladorId) → 200 OK
- `POST /` → crear(dto) → 201 CREATED
- `PUT /{id}` → actualizar(id, dto) → 200 OK
- `DELETE /{id}` → eliminar(id) → 204 NO CONTENT

### TareaController
**Base:** `/api/tareas`

**Endpoints:**
- `GET /{id}` → obtenerPorId(id) → 200 OK
- `GET /` → obtenerTodas() → 200 OK
- `GET /proyecto/{proyectoId}` → obtenerPorProyecto(proyectoId) → 200 OK
- `GET /desarrollador/{desarrolladorId}` → obtenerPorDesarrollador(desarrolladorId) → 200 OK
- `GET /estado/{estado}` → obtenerPorEstado(estado) → 200 OK
- `POST /` → crear(dto) → 201 CREATED
- `PUT /{id}` → actualizar(id, dto) → 200 OK
- `DELETE /{id}` → eliminar(id) → 204 NO CONTENT

---

## 🛡️ EXCEPCIONES

### Excepciones personalizadas:
- `EmailDuplicadoException` (409 CONFLICT)
- `DesarrolladorNoValidoException` (400 BAD REQUEST)
- `ProyectoNoDisponibleException` (400 BAD REQUEST)
- `TareaNoModificableException` (409 CONFLICT)

### GlobalExceptionHandler:
- Maneja todas las excepciones personalizadas
- Maneja `MethodArgumentNotValidException` (400 BAD REQUEST)
- Clase interna `ErrorResponse` con timestamp, status, error, message, path

---

## 🧪 TESTS

### DesarrolladorServiceTest
**Tests requeridos:**
- `testObtenerPorIdSuccess()`
- `testObtenerTodos()`
- `testCrearSuccess()`

### DesarrolladorControllerIntegrationTest
**Tests requeridos:**
- `testObtenerPorIdSuccess()`
- `testObtenerPorIdNotFound()`
- `testCrearSuccess()`

---

## 📋 EJEMPLOS REQUEST/RESPONSE

### Crear Desarrollador (POST /api/desarrolladores)
**Request:**
```json
{
  "nombre": "Carlos",
  "apellido": "García",
  "email": "carlos@empresa.com",
  "especialidad": "Backend",
  "nivelExperiencia": "SENIOR",
  "salarioMensual": 3200.00,
  "fechaContratacion": "2024-01-15"
}
```

**Response (201):**
```json
{
  "id": 1,
  "nombre": "Carlos",
  "apellido": "García",
  "email": "carlos@empresa.com",
  "especialidad": "Backend",
  "nivelExperiencia": "SENIOR",
  "salarioMensual": 3200.00,
  "fechaContratacion": "2024-01-15",
  "activo": true,
  "fechaCreacion": "2025-11-23T10:00:00"
}
```

### Obtener Proyecto (GET /api/proyectos/1)
**Response (200):**
```json
{
  "id": 1,
  "nombre": "Sistema Hospitalario",
  "codigo": "PRJ-2025-001",
  "descripcion": "Sistema de gestión hospitalaria",
  "cliente": "Hospital Central",
  "presupuesto": 150000.00,
  "fechaInicio": "2025-01-01",
  "fechaFinEstimada": "2025-06-01",
  "estado": "EN_DESARROLLO",
  "desarrolladorLider": {
    "id": 1,
    "nombre": "Carlos",
    "apellido": "García",
    "email": "carlos@empresa.com",
    "especialidad": "Backend",
    "nivelExperiencia": "SENIOR"
  },
  "tecnologias": "Java,Spring,MySQL",
  "activo": true,
  "fechaCreacion": "2025-01-01T09:00:00",
  "fechaActualizacion": "2025-01-15T14:30:00"
}
```

### Error de Validación (400)
**Response:**
```json
{
  "timestamp": "2025-11-23T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Error de validación",
  "errors": {
    "email": "El email debe tener un formato válido",
    "salarioMensual": "El salario mínimo es 800.00"
  },
  "path": "/api/desarrolladores"
}
```

---

## ⚙️ CONFIGURACIÓN

- **ProyectosApplication.java:** @SpringBootApplication
- **application.properties:** MySQL, JPA, server.port=8080
- **pom.xml:** spring-boot-starter-web, data-jpa, validation, mysql-connector-java, lombok, spring-boot-starter-test

**¡Buena suerte! 🎯**