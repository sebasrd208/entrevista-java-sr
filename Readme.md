# Sistema de Gestión de Órdenes de Transporte

## 1. Descripción del proyecto

Aplicación backend para la gestión de órdenes de transporte de una empresa de movilidad, desarrollada con Java y Spring Boot bajo una arquitectura de microservicios.
El sistema permite administrar órdenes, conductores, asignaciones y usuarios, implementando comunicación entre servicios, seguridad, persistencia de datos y mecanismos de resiliencia.
El proyecto fue desarrollado tomando como referencia un examen técnico para Backend Java Senior, incorporando mejoras arquitectónicas y técnicas adicionales.

## 2. Arquitectura del sistema

El sistema está compuesto por los siguientes microservicios y componentes:

- **DiscoveryServer:** registro y descubrimiento de microservicios mediante Netflix Eureka.
- **ApiGateway:** punto de entrada para las solicitudes, enrutamiento y gestión de usuarios y seguridad mediante Spring Security.
- **Ordenes:** administración de órdenes de transporte y sus estados.
- **Conductores:** registro y consulta de conductores.
- **Asignaciones:** asignación de conductores a órdenes y gestión de archivos adjuntos.

La comunicación entre microservicios se realiza mediante OpenFeign y RestTemplate.

## 3. Tecnologías utilizadas

### Backend
- Java
- Spring Boot
- Spring Cloud
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Spring Security
- Spring Data JPA
- Hibernate
- Spring Web
- OpenFeign
- RestTemplate

### Persistencia
- Oracle Database
- H2 Database
- PL/SQL
- Paquetes y procedimientos almacenados.

### Seguridad y resiliencia
- Spring Security
- Resilience4j
- Circuit Breaker

### Documentación y pruebas
- Springdoc OpenAPI / Swagger
- JUnit 5
- Mockito

### Manejo de errores y logs
- RestControllerAdvice
- SLF4J

### Herramientas
- Maven
- Git
- Postman

## 4. Funcionalidades principales

### Gestión de órdenes
- Registro y consulta de órdenes.
- Listado y filtrado de órdenes.
- Actualización de estados.
- Validación de transiciones entre estados.

### Gestión de conductores
- Registro de conductores.
- Consulta de conductores activos.

### Asignación de órdenes
- Asignación de conductores a órdenes.
- Validación de disponibilidad del conductor.
- Validación del estado de la orden.
- Carga de documentos PDF.
- Carga de imágenes PNG y JPG.
- Implementación de Circuit Breaker mediante Resilience4j para mejorar la tolerancia a fallos en la comunicación entre servicios.

### Gestión de usuarios y seguridad
- Registro de usuarios sin cuentas predeterminadas.
- Asignación de roles a los usuarios.
- Protección de recursos mediante Spring Security.

## 5. Persistencia de datos

El sistema utiliza diferentes estrategias de persistencia según las responsabilidades de cada componente.

**Oracle Database**
- Utilizada en los microservicios de Órdenes y Conductores.
- Integración con Spring Data JPA.
- Implementación de paquetes PL/SQL y procedimientos almacenados para la lógica de negocio.

**H2 Database**
- Utilizada en los componentes de Usuarios y Asignaciones.
- Persistencia mediante Spring Data JPA y Hibernate.
- Base de datos embebida, sin necesidad de instalar un servidor externo.

## 6. Manejo de excepciones y logging

- **RestControllerAdvice:** manejo centralizado de excepciones y generación de respuestas de error.
- **SLF4J:** registro de eventos e información relevante durante la ejecución de los microservicios.
- **Resilience4j:** mecanismos de resiliencia mediante Circuit Breaker en el microservicio de Asignaciones.

## 7. Documentación de API REST

La documentación de las API REST se genera mediante Springdoc OpenAPI y Swagger.

Las especificaciones YAML se encuentran en la raíz del repositorio:

| Archivo | Componente |
|---|---|
| `ordenes-api.yaml` | Órdenes |
| `conductores-api.yaml` | Conductores |
| `asignaciones-api.yaml` | Asignaciones |
| `usuarios-apigateway-api.yaml` | Usuarios / API Gateway |

## 8. Pruebas unitarias

El proyecto incluye pruebas unitarias implementadas con:

- **JUnit 5:** ejecución y organización de pruebas.
- **Mockito:** simulación de dependencias y aislamiento de componentes durante las pruebas.

## 9. Instalación y ejecución

### Requisitos previos
- Java.
- Maven.
- Oracle Database.
- IDE de desarrollo.

### Configuración de Oracle

1. Ubicar la carpeta `Scripts` del repositorio.
2. Ejecutar en Oracle los scripts correspondientes para crear las tablas, paquetes, procedimientos almacenados y triggers.
3. Configurar la URL de conexión, usuario y contraseña en los archivos `application.properties` de los microservicios de Órdenes y Conductores.

Los componentes de Usuarios y Asignaciones utilizan H2 como base de datos embebida, por lo que no requieren configurar un servidor de base de datos externo.

### Ejecución

1. Clonar el repositorio.
2. Importar los proyectos en el entorno de desarrollo.
3. Compilar cada proyecto mediante Maven.
4. Iniciar DiscoveryServer.
5. Iniciar los microservicios de Órdenes, Conductores y Asignaciones.
6. Iniciar ApiGateway.
7. Acceder a las API REST mediante el Gateway.

## 10. Autor
Sebastian Ramiro Diaz