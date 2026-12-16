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
- JWT (JSON Web Token)
- JJWT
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
- Autenticación inicial mediante HTTP Basic Authentication.
- Generación de tokens JWT mediante JJWT.
- Firma de tokens utilizando el algoritmo HS256.
- Vigencia de los tokens de cinco minutos.
- Inclusión de la identidad y los roles del usuario dentro del token.
- Validación automática de los tokens mediante un filtro de Spring Security.
- Control de acceso a las operaciones según los roles `USER` y `ADMIN`.

El proceso de autenticación funciona de la siguiente manera:

1. El usuario solicita un token mediante el endpoint `POST /auth/token`, proporcionando sus credenciales mediante Basic Auth.
2. El API Gateway valida las credenciales y los permisos correspondientes al usuario.
3. Si la autenticación y autorización son correctas, se genera un JWT con una vigencia de cinco minutos.
4. El cliente utiliza el token generado para realizar solicitudes posteriores a través del API Gateway.
5. El filtro JWT valida automáticamente la firma, vigencia e información del usuario antes de permitir el acceso a los recursos protegidos.

Los permisos se determinan mediante los roles asignados:

- **USER:** puede realizar operaciones de consulta mediante solicitudes GET.
- **ADMIN:** puede realizar operaciones de consulta y modificación, incluyendo POST, PUT, PATCH y DELETE.

El token puede utilizarse en los diferentes endpoints del Gateway; los permisos de acceso dependen de los roles asociados al usuario.

## 5. Persistencia de datos

El sistema utiliza diferentes estrategias de persistencia según las responsabilidades de cada componente.

**Oracle Database**
- Utilizada en los microservicios de Órdenes y Conductores.
- Integración con Spring Data JPA.
- Implementación de paquetes PL/SQL y procedimientos almacenados para la lógica de negocio.

**H2 Database**
- Utilizada en los componentes de Usuarios y Asignaciones.
- Persistencia mediante Spring Data JPA y Hibernate.
- Base de datos embebida, sin necesidad de instalar un servidor de base de datos externo.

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
- Java 21.
- Maven.
- Oracle Database.
- IDE de desarrollo.

### Configuración de Oracle

1. Ubicar la carpeta `Scripts` del repositorio.
2. Ejecutar en Oracle los scripts correspondientes para crear las tablas, paquetes, procedimientos almacenados y triggers.
3. Configurar la URL de conexión, usuario y contraseña en los archivos `application.properties` de los microservicios de Órdenes y Conductores.

Los componentes de Usuarios y Asignaciones utilizan H2 como base de datos embebida, por lo que no requieren configurar un servidor de base de datos externo.

### Configuración de JWT

El API Gateway requiere una clave secreta para generar y validar los tokens JWT mediante el algoritmo HS256.

Para generar y configurar esta clave:

1. Crear una clase Java temporal para generar una clave segura utilizando JJWT:

```java
import io.jsonwebtoken.Jwts;
import java.util.Base64;

public class GenerarClave {
    public static void main(String[] args) {
        byte[] key = Jwts.SIG.HS256.key().build().getEncoded();
        System.out.println(Base64.getEncoder().encodeToString(key));
    }
}
```

2. Ejecutar la clase y copiar el valor Base64 generado.
3. Configurar una variable de entorno llamada `JWT_SECRET` con el valor obtenido.

**Ejemplos de configuración según el sistema operativo:**

Windows CMD:
```cmd
set JWT_SECRET=CLAVE_BASE64_GENERADA
```

Windows PowerShell:
```powershell
$env:JWT_SECRET="CLAVE_BASE64_GENERADA"
```

Linux / macOS:
```bash
export JWT_SECRET="CLAVE_BASE64_GENERADA"
```

También es posible configurar esta variable desde las opciones de ejecución del IDE utilizado.

El archivo `application.properties` del API Gateway debe contener:

```properties
jwt.secret=${JWT_SECRET}
jwt.expiration=300000
```

**Importante:**
- La clave debe estar codificada en Base64 estándar y ser compatible con HS256.
- No se deben incluir comillas ni espacios adicionales en el valor real de la variable.
- No se debe publicar la clave secreta en el repositorio.
- Cada entorno debe disponer de su propia clave secreta.
- La variable debe estar disponible para el proceso que ejecuta ApiGateway.

### Consideraciones durante el arranque de ApiGateway

Durante la inicialización del API Gateway puede presentarse un error relacionado con la decodificación de la clave secreta JWT.

Este problema puede ocurrir cuando la variable `JWT_SECRET` no está configurada o contiene una cadena que no corresponde al formato Base64 estándar.

Uno de los errores identificados durante el desarrollo fue:

```text
io.jsonwebtoken.io.DecodingException:
Illegal base64 character: '_'
```

**Solución:**

1. Generar nuevamente una clave utilizando el procedimiento descrito en la sección de configuración de JWT.
2. Verificar que la clave generada utilice Base64 estándar y no Base64URL.
3. Actualizar el valor de `JWT_SECRET` en las variables de entorno del sistema o del entorno de ejecución utilizado.
4. Reiniciar ApiGateway.

Si la clave está correctamente configurada, `JWTService` podrá inicializarse y Spring Boot podrá continuar con el arranque del API Gateway.

### Ejecución

1. Clonar el repositorio.
2. Importar los proyectos en el entorno de desarrollo.
3. Compilar cada proyecto mediante Maven.
4. Configurar la variable de entorno `JWT_SECRET` para ApiGateway.
5. Iniciar DiscoveryServer.
6. Iniciar los microservicios de Órdenes, Conductores y Asignaciones.
7. Iniciar ApiGateway.
8. Acceder a las API REST mediante el Gateway.

## 10. Autor

Sebastian Ramiro Diaz