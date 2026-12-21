# Sistema de Gestión de Órdenes de Transporte

## 1. Descripción del proyecto

Aplicación backend para la gestión de órdenes de transporte de una empresa de movilidad, desarrollada con Java y Spring Boot bajo una arquitectura de microservicios.

El sistema permite administrar órdenes, conductores, asignaciones y usuarios, implementando comunicación entre servicios, persistencia de datos, seguridad, validaciones y mecanismos de resiliencia.

El proyecto fue desarrollado tomando como referencia un examen técnico para Backend Java Senior, incorporando mejoras arquitectónicas y técnicas adicionales.

## 2. Arquitectura del sistema

El sistema está compuesto por los siguientes microservicios y componentes:

- **DiscoveryServer:** registro y descubrimiento de microservicios mediante Netflix Eureka.
- **ApiGateway:** punto de entrada para las solicitudes, enrutamiento, gestión de usuarios y seguridad mediante Spring Security y JWT.
- **Ordenes:** administración de órdenes de transporte y sus estados.
- **Conductores:** registro y consulta de conductores.
- **Asignaciones:** asignación de conductores a órdenes y gestión de archivos adjuntos.

La comunicación entre microservicios se realiza mediante OpenFeign y RestTemplate.

La arquitectura utiliza un API Gateway para centralizar el acceso a los servicios y aplicar mecanismos de autenticación y autorización.

## 3. Tecnologías utilizadas

### Backend
- Java 21.
- Spring Boot.
- Spring Cloud.
- Spring Cloud Netflix Eureka.
- Spring Cloud Gateway.
- Spring Security.
- Spring Data JPA.
- Hibernate.
- Spring Web.
- OpenFeign.
- RestTemplate.

### Persistencia
- Oracle Database.
- JPA / Hibernate.
- EntityManager.
- StoredProcedureQuery.
- PL/SQL.
- Paquetes y procedimientos almacenados.
- Cursores REF_CURSOR.

### Seguridad y resiliencia
- Spring Security.
- JWT (JSON Web Token).
- JJWT.
- HMAC-SHA256 (HS256).
- Resilience4j.
- Circuit Breaker.

### Documentación y pruebas
- Springdoc OpenAPI.
- Swagger.
- JUnit 5.
- Mockito.

### Manejo de errores y logs
- RestControllerAdvice.
- Excepciones personalizadas.
- SLF4J.
- Logging mediante la anotación @Slf4j.

### Herramientas
- Maven.
- Git.
- Postman.
- IntelliJ IDEA.

## 4. Funcionalidades principales

### Gestión de órdenes

- Registro y consulta de órdenes.
- Listado y filtrado de órdenes.
- Actualización de estados.
- Validación de transiciones entre estados.
- Persistencia mediante Oracle Database y procedimientos almacenados.

### Gestión de conductores

- Registro de conductores.
- Consulta de conductores activos.
- Validación de información.
- Persistencia mediante Oracle Database y procedimientos almacenados.

### Asignación de órdenes

- Asignación de conductores a órdenes.
- Validación de disponibilidad del conductor.
- Validación del estado de la orden.
- Carga de documentos PDF.
- Carga de imágenes PNG y JPG.
- Implementación de Circuit Breaker mediante Resilience4j para mejorar la tolerancia a fallos durante la comunicación entre servicios.
- Persistencia mediante Oracle Database y procedimientos almacenados.

### Gestión de usuarios y seguridad

La seguridad se implementa mediante Spring Security y JWT, utilizando autenticación y autorización basadas en roles.

Características principales:

- Registro de usuarios y asignación de roles.
- Autenticación mediante HTTP Basic para solicitar la generación de tokens.
- Generación de JWT mediante JJWT.
- Firma de tokens utilizando HS256 (HMAC-SHA256).
- Vigencia de los tokens de cinco minutos (300 segundos).
- Inclusión de la identidad y las autoridades del usuario dentro del token.
- Inclusión de la fecha de emisión (`iat`) y expiración (`exp`).
- Vinculación del token con el método HTTP y la ruta autorizada.
- Validación de firma, expiración y permisos de la solicitud.
- Filtro personalizado basado en OncePerRequestFilter.
- Autenticación mediante SecurityContextHolder.
- Control de acceso mediante los roles USER y ADMIN.
- Aplicación de una política de sesiones stateless.
- Rechazo de tokens expirados o que no cumplan las validaciones correspondientes.

#### Funcionamiento de la autenticación JWT

1. El administrador solicita un token mediante el endpoint `POST /auth/token`, proporcionando sus credenciales mediante HTTP Basic.
2. En el cuerpo de la solicitud indica el método HTTP y la ruta para los que necesita autorización.
3. Spring Security valida las credenciales y comprueba que el usuario tenga el rol ADMIN.
4. AuthController valida que el método HTTP y la ruta solicitados estén permitidos.
5. JWTService genera un token firmado que contiene el nombre de usuario, sus autoridades, el método HTTP y la ruta autorizada.
6. El token incorpora las fechas de emisión (`iat`) y expiración (`exp`), estableciendo una vigencia de cinco minutos.
7. El API responde con el token generado, su tipo de autorización y el tiempo de vigencia.
8. El cliente utiliza el token mediante el encabezado `Authorization` con el esquema `Bearer`.
9. JWTAuthenticationFilter intercepta las solicitudes protegidas y valida la firma, expiración, método HTTP y ruta del token.
10. Si las validaciones son correctas, se establece la autenticación en SecurityContextHolder y Spring Security evalúa los permisos de acceso.
11. Cuando el token expira, deja de ser válido y el cliente debe solicitar uno nuevo mediante el endpoint de autenticación.

#### Ejemplo de solicitud para generar un token

**Endpoint:**

`POST /auth/token`

**Encabezado de autenticación:**

`Authorization: Basic <credenciales_codificadas>`

**Cuerpo de la solicitud (JSON):**

```json
{
    "method": "GET",
    "path": "/asignaciones/mostrar"
}
```

En este ejemplo, el cliente solicita un token asociado a una petición GET para la ruta `/asignaciones/mostrar`.

#### Respuesta de generación de token

El endpoint `POST /auth/token` devuelve una respuesta JSON con la siguiente estructura:

```json
{
    "expiresIn": 300,
    "token": "TOKEN_GENERADO",
    "tokenType": "Bearer"
}
```

Descripción de los campos:

- **expiresIn:** tiempo de vigencia del token expresado en segundos.
- **token:** JWT firmado generado para el usuario autenticado.
- **tokenType:** esquema de autorización que debe utilizarse para enviar el token.

La vigencia también se encuentra incorporada en el propio JWT mediante el claim `exp`. El valor `TOKEN_GENERADO` es únicamente un marcador ilustrativo; la respuesta real contiene el token firmado.

#### Autorización por roles

- **USER:** cuenta con permisos de consulta mediante solicitudes GET, conforme a las reglas de autorización configuradas.
- **ADMIN:** cuenta con permisos administrativos para consultar y ejecutar operaciones de modificación, conforme a las reglas de autorización configuradas.

La generación de tokens mediante `/auth/token` está restringida a usuarios con el rol ADMIN.

Además, cada JWT queda vinculado al método HTTP y a la ruta para los que fue generado. Por lo tanto, no puede utilizarse indistintamente para cualquier endpoint.

## 5. Persistencia de datos

El sistema utiliza Oracle Database como motor de persistencia para los componentes de Órdenes, Conductores, Asignaciones y la gestión de usuarios del API Gateway.

La estrategia de acceso a datos se basa en JPA, Hibernate, EntityManager y procedimientos almacenados de Oracle.

### Oracle Database

Los componentes utilizan paquetes PL/SQL y procedimientos almacenados para encapsular las operaciones de acceso y manipulación de datos.

Características:

- Integración con JPA y Hibernate.
- Acceso a procedimientos almacenados mediante EntityManager y StoredProcedureQuery.
- Implementación de paquetes PL/SQL para centralizar la lógica de negocio.
- Procedimientos almacenados para operaciones de consulta, registro, actualización y eliminación.
- Manejo de cursores REF_CURSOR para recuperar resultados.
- Uso de triggers para automatizar determinadas operaciones de base de datos.

### Componentes que utilizan Oracle

- **Órdenes:** gestión de órdenes y sus estados mediante paquetes y procedimientos almacenados.
- **Conductores:** registro y consulta de conductores mediante paquetes y procedimientos almacenados.
- **Asignaciones:** gestión de asignaciones y operaciones relacionadas mediante paquetes y procedimientos almacenados.
- **ApiGateway:** gestión de usuarios mediante procedimientos almacenados para las operaciones de consulta y persistencia.

Esta estrategia permite mantener la lógica de persistencia centralizada en Oracle y separar las responsabilidades entre los microservicios y la base de datos.

## 6. Manejo de excepciones y logging

El proyecto incorpora mecanismos para centralizar el manejo de errores y facilitar el seguimiento de la ejecución de los servicios.

### Manejo de excepciones

- **RestControllerAdvice:** centraliza el tratamiento de excepciones generadas durante la ejecución de los endpoints.
- **Excepciones personalizadas:** permiten representar errores específicos de negocio y de acceso a recursos.
- **Respuestas HTTP:** los errores se traducen en códigos de estado adecuados, acompañados de información descriptiva.
- **Validaciones:** se comprueba la información recibida antes de ejecutar las operaciones correspondientes.
- **Manejo de excepciones de persistencia:** se controlan errores derivados de las operaciones realizadas contra Oracle Database.

### Logging

Se utiliza SLF4J para registrar eventos relevantes durante la ejecución de los componentes.

Mediante la anotación @Slf4j se facilita la incorporación de registros en los servicios, permitiendo documentar:

- Inicio y finalización de operaciones.
- Consultas y operaciones de negocio.
- Resultados relevantes.
- Errores y excepciones durante la ejecución.

## 7. Documentación de API REST

La documentación de las API REST se genera mediante Springdoc OpenAPI y Swagger.

Las especificaciones YAML se encuentran en la raíz del repositorio:

| Archivo | Componente |
|---|---|
| `ordenes-api.yaml` | Órdenes |
| `conductores-api.yaml` | Conductores |
| `asignaciones-api.yaml` | Asignaciones |
| `usuarios-apigateway-api.yaml` | Usuarios / API Gateway |

Swagger permite consultar los endpoints disponibles y revisar sus parámetros, solicitudes y respuestas.

## 8. Pruebas unitarias

El proyecto incorpora pruebas unitarias utilizando JUnit 5 y Mockito para verificar el comportamiento de los componentes de forma aislada.

### Tecnologías utilizadas

- **JUnit 5:** estructura, ejecución y validación de pruebas.
- **Mockito:** simulación de dependencias y aislamiento de componentes.
- **Assertions:** comprobación de resultados y excepciones esperadas.
- **verify / verifyNoInteractions:** validación de las interacciones con las dependencias simuladas.

### Escenarios de prueba

Las pruebas contemplan diferentes escenarios de funcionamiento:

- Validación de operaciones de los servicios.
- Consultas y operaciones de registro.
- Manejo de resultados inexistentes.
- Validación de reglas de negocio.
- Manejo de excepciones de persistencia.
- Verificación de respuestas de los controladores.
- Validación de rutas y métodos HTTP permitidos.
- Generación de tokens JWT.
- Comprobación de la identidad y las autoridades incluidas en el token.
- Validación de operaciones permitidas y rechazadas.

También se utilizan pruebas con Mockito para simular errores de persistencia y verificar que los servicios respondan de manera controlada ante situaciones excepcionales.

## 9. Instalación y ejecución

### Requisitos previos

- Java 21.
- Maven.
- Oracle Database.
- IDE de desarrollo.
- Git.

### Configuración de Oracle

1. Ubicar la carpeta `Scripts` del repositorio.
2. Ejecutar en Oracle los scripts correspondientes para crear las tablas, paquetes, procedimientos almacenados y triggers.
3. Configurar la URL de conexión, usuario y contraseña en los archivos `application.properties` de los componentes que utilizan Oracle.
4. Verificar que la base de datos esté disponible antes de iniciar los servicios correspondientes.

### Configuración de JWT

La configuración de JWT se encuentra implementada en la clase `JWTConfig` del API Gateway, que proporciona el bean `SecretKey` utilizado por `JWTService` para firmar y validar los tokens mediante HS256.

La vigencia de los tokens se configura en `application.properties`:

```properties
jwt.expiration=300000
```

El valor se expresa en milisegundos, por lo que equivale a 300 segundos o cinco minutos.

La expiración se incorpora al JWT mediante el claim `exp`. Cuando el token alcanza su fecha de expiración, deja de ser válido y es necesario solicitar uno nuevo.

No es necesario generar claves adicionales ni configurar variables de entorno para ejecutar el proyecto, siempre que la configuración incluida en `JWTConfig` esté correctamente establecida.

### Ejecución de los microservicios

1. Clonar el repositorio.
2. Importar los proyectos en el entorno de desarrollo.
3. Configurar las conexiones de Oracle Database.
4. Ejecutar los scripts de creación de tablas, paquetes, procedimientos almacenados y triggers.
5. Compilar los proyectos mediante Maven.
6. Iniciar DiscoveryServer.
7. Iniciar los microservicios de Órdenes, Conductores y Asignaciones.
8. Iniciar ApiGateway.
9. Verificar el registro de los servicios en Eureka.
10. Consumir las API REST mediante el API Gateway.

## 10. Consideraciones sobre Docker y despliegue

### Contenerización del proyecto

La implementación y despliegue mediante Docker no pudieron completarse debido a limitaciones de almacenamiento disponibles en el entorno local de desarrollo.

Por este motivo, se priorizó documentar un procedimiento de instalación y ejecución manual que permita reproducir el entorno del proyecto en otro equipo, sin depender de la configuración local del desarrollador.

Las instrucciones incluyen:

- Requisitos de software y versiones necesarias.
- Configuración de Java y Maven.
- Configuración de la conexión a Oracle Database.
- Ejecución de scripts SQL y PL/SQL.
- Configuración de los microservicios.
- Orden de inicio de los componentes.
- Verificación del registro de servicios mediante Eureka.
- Acceso a las API REST a través del API Gateway.

De esta manera, cualquier desarrollador puede preparar un entorno de ejecución independiente siguiendo los pasos documentados en este README.

**Nota:** la ejecución mediante Docker queda como una mejora pendiente del proyecto.

## 11. Autor

Sebastian Ramiro Diaz