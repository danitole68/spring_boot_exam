-- Crear base de datos si no existe
CREATE DATABASE IF NOT EXISTS proyectosdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE proyectosdb;

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- Crear usuario si no existe
CREATE USER IF NOT EXISTS 'proyectos_user'@'%' IDENTIFIED BY 'proyectos_pass';
GRANT ALL PRIVILEGES ON proyectosdb.* TO 'proyectos_user'@'%';
FLUSH PRIVILEGES;

-- Eliminar tablas si existen (en orden correcto por las FK)
DROP TABLE IF EXISTS tareas;
DROP TABLE IF EXISTS proyectos;
DROP TABLE IF EXISTS desarrolladores;

-- Tabla: desarrolladores
CREATE TABLE desarrolladores (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 nombre VARCHAR(50) NOT NULL,
                                 apellido VARCHAR(50) NOT NULL,
                                 email VARCHAR(100) NOT NULL UNIQUE,
                                 especialidad VARCHAR(50) NOT NULL,
                                 nivel_experiencia VARCHAR(20) NOT NULL,
                                 salario_mensual DECIMAL(10,2) NOT NULL,
                                 fecha_contratacion DATE NOT NULL,
                                 activo BOOLEAN DEFAULT TRUE,
                                 fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 INDEX idx_email (email),
                                 INDEX idx_activo (activo),
                                 INDEX idx_especialidad (especialidad)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: proyectos
CREATE TABLE proyectos (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL UNIQUE,
                           codigo VARCHAR(20) NOT NULL UNIQUE,
                           descripcion VARCHAR(500),
                           cliente VARCHAR(100) NOT NULL,
                           presupuesto DECIMAL(10,2) NOT NULL,
                           fecha_inicio DATE NOT NULL,
                           fecha_fin_estimada DATE NOT NULL,
                           estado VARCHAR(30) NOT NULL,
                           desarrollador_lider_id BIGINT NOT NULL,
                           tecnologias VARCHAR(255) NOT NULL,
                           activo BOOLEAN DEFAULT TRUE,
                           fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           FOREIGN KEY (desarrollador_lider_id) REFERENCES desarrolladores(id),
                           INDEX idx_codigo (codigo),
                           INDEX idx_estado (estado),
                           INDEX idx_activo (activo),
                           INDEX idx_lider (desarrollador_lider_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: tareas
CREATE TABLE tareas (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        proyecto_id BIGINT NOT NULL,
                        desarrollador_asignado_id BIGINT NOT NULL,
                        titulo VARCHAR(200) NOT NULL,
                        descripcion VARCHAR(1000),
                        prioridad VARCHAR(20) NOT NULL,
                        estado VARCHAR(20) NOT NULL,
                        horas_estimadas INT NOT NULL,
                        horas_reales INT DEFAULT 0,
                        fecha_asignacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        fecha_limite DATE NOT NULL,
                        fecha_completada TIMESTAMP NULL,
                        fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        FOREIGN KEY (proyecto_id) REFERENCES proyectos(id) ON DELETE CASCADE,
                        FOREIGN KEY (desarrollador_asignado_id) REFERENCES desarrolladores(id),
                        INDEX idx_proyecto (proyecto_id),
                        INDEX idx_desarrollador (desarrollador_asignado_id),
                        INDEX idx_estado (estado),
                        INDEX idx_prioridad (prioridad)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- DATOS DE EJEMPLO
-- ========================================

-- Insertar desarrolladores
INSERT INTO desarrolladores (nombre, apellido, email, especialidad, nivel_experiencia, salario_mensual, fecha_contratacion, activo) VALUES
                                                                                                                                        ('Carlos', 'García', 'carlos.garcia@empresa.com', 'Backend', 'SENIOR', 3500.00, '2020-01-15', TRUE),
                                                                                                                                        ('Laura', 'Martínez', 'laura.martinez@empresa.com', 'Frontend', 'LEAD', 4200.00, '2019-03-10', TRUE),
                                                                                                                                        ('Miguel', 'López', 'miguel.lopez@empresa.com', 'FullStack', 'SENIOR', 3800.00, '2020-06-20', TRUE),
                                                                                                                                        ('Ana', 'Rodríguez', 'ana.rodriguez@empresa.com', 'DevOps', 'SEMI_SENIOR', 2800.00, '2021-09-05', TRUE),
                                                                                                                                        ('David', 'Fernández', 'david.fernandez@empresa.com', 'Backend', 'JUNIOR', 1800.00, '2023-02-01', TRUE),
                                                                                                                                        ('Elena', 'Sánchez', 'elena.sanchez@empresa.com', 'Frontend', 'SEMI_SENIOR', 2600.00, '2022-04-12', TRUE),
                                                                                                                                        ('Javier', 'Torres', 'javier.torres@empresa.com', 'Mobile', 'SENIOR', 3600.00, '2020-11-08', TRUE),
                                                                                                                                        ('Isabel', 'Ruiz', 'isabel.ruiz@empresa.com', 'FullStack', 'JUNIOR', 1900.00, '2023-05-15', TRUE),
                                                                                                                                        ('Pedro', 'Díaz', 'pedro.diaz@empresa.com', 'Backend', 'LEAD', 4500.00, '2018-07-20', TRUE),
                                                                                                                                        ('Sofía', 'Moreno', 'sofia.moreno@empresa.com', 'Frontend', 'SEMI_SENIOR', 2700.00, '2022-01-10', FALSE);

-- Insertar proyectos
INSERT INTO proyectos (nombre, codigo, descripcion, cliente, presupuesto, fecha_inicio, fecha_fin_estimada, estado, desarrollador_lider_id, tecnologias, activo) VALUES
                                                                                                                                                                     ('Sistema de Gestión Empresarial', 'PRJ-2024-001', 'Desarrollo de ERP completo para gestión de recursos empresariales', 'TechCorp SA', 150000.00, '2024-01-10', '2024-12-31', 'EN_DESARROLLO', 1, 'Java,Spring Boot,MySQL,Docker,Angular', TRUE),
                                                                                                                                                                     ('Plataforma E-commerce', 'PRJ-2024-002', 'Tienda online con pasarela de pago y gestión de inventario', 'ShopFast Ltd', 80000.00, '2024-03-01', '2024-09-30', 'EN_DESARROLLO', 2, 'React,Node.js,MongoDB,AWS,Stripe', TRUE),
                                                                                                                                                                     ('App Móvil de Delivery', 'PRJ-2024-003', 'Aplicación móvil multiplataforma para pedidos a domicilio', 'FoodExpress', 120000.00, '2024-02-15', '2024-11-15', 'EN_PRUEBAS', 3, 'React Native,Firebase,Node.js,PostgreSQL', TRUE),
                                                                                                                                                                     ('Portal de Educación Online', 'PRJ-2025-001', 'Plataforma de cursos online con videoconferencia integrada', 'EduLearn', 95000.00, '2025-01-05', '2025-08-31', 'PLANIFICACION', 9, 'Spring Boot,Vue.js,MySQL,Zoom API,Docker', TRUE),
                                                                                                                                                                     ('Sistema de Reservas Hoteleras', 'PRJ-2023-005', 'Sistema de reservas y gestión hotelera completado', 'HotelChain Inc', 110000.00, '2023-06-01', '2024-01-31', 'FINALIZADO', 1, 'Java,Spring Boot,PostgreSQL,Redis,Angular', TRUE);

-- Insertar tareas para el Proyecto 1 (Sistema de Gestión Empresarial)
INSERT INTO tareas (proyecto_id, desarrollador_asignado_id, titulo, descripcion, prioridad, estado, horas_estimadas, horas_reales, fecha_limite) VALUES
                                                                                                                                                     (1, 1, 'Implementar módulo de autenticación JWT', 'Crear endpoints de login, registro y refresh token con Spring Security', 'ALTA', 'COMPLETADA', 16, 18, '2024-02-15'),
                                                                                                                                                     (1, 5, 'Diseñar base de datos relacional', 'Crear modelo ER y script SQL para todas las entidades del sistema', 'CRITICA', 'COMPLETADA', 24, 22, '2024-02-01'),
                                                                                                                                                     (1, 1, 'Desarrollar API REST de gestión de usuarios', 'CRUD completo de usuarios con validaciones y permisos', 'ALTA', 'EN_PROGRESO', 32, 20, '2025-02-28'),
                                                                                                                                                     (1, 5, 'Implementar sistema de roles y permisos', 'Sistema de autorización basado en roles (RBAC)', 'ALTA', 'PENDIENTE', 40, 0, '2025-03-15'),
                                                                                                                                                     (1, 6, 'Crear componente de dashboard principal', 'Dashboard con gráficos y estadísticas en tiempo real', 'MEDIA', 'EN_PROGRESO', 28, 15, '2025-03-10');

-- Insertar tareas para el Proyecto 2 (Plataforma E-commerce)
INSERT INTO tareas (proyecto_id, desarrollador_asignado_id, titulo, descripcion, prioridad, estado, horas_estimadas, horas_reales, fecha_limite) VALUES
                                                                                                                                                     (2, 2, 'Diseñar catálogo de productos con React', 'Componentes reutilizables para listado y detalle de productos', 'ALTA', 'COMPLETADA', 20, 19, '2024-04-15'),
                                                                                                                                                     (2, 6, 'Integrar pasarela de pago Stripe', 'Implementar checkout y procesamiento de pagos seguro', 'CRITICA', 'EN_PROGRESO', 30, 18, '2025-02-28'),
                                                                                                                                                     (2, 2, 'Implementar carrito de compras persistente', 'Carrito con localStorage y sincronización con backend', 'ALTA', 'EN_REVISION', 16, 16, '2025-02-20'),
                                                                                                                                                     (2, 5, 'Desarrollar sistema de gestión de inventario', 'API para control de stock y notificaciones de reposición', 'MEDIA', 'PENDIENTE', 35, 0, '2025-03-20');

-- Insertar tareas para el Proyecto 3 (App Móvil de Delivery)
INSERT INTO tareas (proyecto_id, desarrollador_asignado_id, titulo, descripcion, prioridad, estado, horas_estimadas, horas_reales, fecha_limite) VALUES
                                                                                                                                                     (3, 7, 'Implementar geolocalización en tiempo real', 'Tracking de repartidores con Google Maps API', 'CRITICA', 'COMPLETADA', 40, 45, '2024-05-30'),
                                                                                                                                                     (3, 8, 'Crear sistema de notificaciones push', 'Notificaciones de estado de pedido con Firebase Cloud Messaging', 'ALTA', 'EN_REVISION', 24, 22, '2025-02-25'),
                                                                                                                                                     (3, 7, 'Desarrollar módulo de chat en tiempo real', 'Chat entre cliente y repartidor usando WebSockets', 'MEDIA', 'EN_PROGRESO', 32, 20, '2025-03-05'),
                                                                                                                                                     (3, 3, 'Implementar sistema de valoraciones', 'Rating de restaurantes, platos y repartidores', 'BAJA', 'PENDIENTE', 18, 0, '2025-03-30');

-- Insertar tareas para el Proyecto 4 (Portal de Educación Online)
INSERT INTO tareas (proyecto_id, desarrollador_asignado_id, titulo, descripcion, prioridad, estado, horas_estimadas, horas_reales, fecha_limite) VALUES
                                                                                                                                                     (4, 9, 'Diseñar arquitectura del sistema', 'Definir microservicios, base de datos y flujos de integración', 'CRITICA', 'PENDIENTE', 40, 0, '2025-02-28'),
                                                                                                                                                     (4, 3, 'Implementar gestión de cursos y módulos', 'CRUD de cursos con estructura jerárquica de contenidos', 'ALTA', 'PENDIENTE', 50, 0, '2025-03-31'),
                                                                                                                                                     (4, 6, 'Integrar reproductor de video adaptativo', 'Player con calidad adaptativa y marcadores de progreso', 'ALTA', 'PENDIENTE', 30, 0, '2025-04-15'),
                                                                                                                                                     (4, 4, 'Configurar infraestructura CI/CD', 'Pipeline de despliegue automatizado con Docker y Kubernetes', 'MEDIA', 'PENDIENTE', 35, 0, '2025-03-20');

-- Verificar datos insertados
SELECT 'Desarrolladores insertados:' as Info, COUNT(*) as Total FROM desarrolladores;
SELECT 'Proyectos insertados:' as Info, COUNT(*) as Total FROM proyectos;
SELECT 'Tareas insertadas:' as Info, COUNT(*) as Total FROM tareas;