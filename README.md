# SmartCloset - Java Spring Boot Backend

## Descripción del Proyecto

Este repositorio contiene la API REST centralizada de **SmartCloset**, el componente Backend encargado de gestionar la lógica de negocio, la persistencia de datos, la autenticación y la integración con servicios de Inteligencia Artificial. 

El sistema actúa como el núcleo de la aplicación, abstrayendo flujos complejos como el procesamiento de imágenes para la catalogación automática de prendas y el motor de recomendación predictiva de atuendos (*outfits*) en función de variables meteorológicas.

## Arquitectura del Sistema

La aplicación está desarrollada sobre el framework **Spring Boot** y sigue una arquitectura modular en capas perfectamente desacopladas, lo que garantiza alta cohesión y bajo acoplamiento:

* **Capa de Configuración (`config/`)**: Centraliza los componentes de infraestructura globales del sistema. Implementa la inicialización controlada del SDK de administración de Firebase y los interceptores de seguridad para la validación de tokens de acceso (`WebMvcConfig`, `FirebaseConfig`, `FirebaseAuthInterceptor`).
* **Capa de Controladores (`controller/`)**: Expone los endpoints de la API REST que consume el cliente móvil. Gestiona las peticiones HTTP entrantes, mapea los payloads y delega la ejecución a la capa de servicio (`ArmarioController`, `OutfitController`, `UsuarioController`).
* **Capa de Servicio (`service/`)**: Contiene la lógica de negocio pura y las integraciones con servicios externos. Es la capa encargada de orquestar las transacciones y las llamadas a los modelos de lenguaje (`ArmarioService`, `OutfitRecommenderService`).
* **Capa de Persistencia / Repositorios (`repository/`)**: Interfaces que extienden de Spring Data JPA para la abstracción de consultas y operaciones CRUD orientadas a la base de datos (`ElementoArmarioRepository`, `UsuarioRepository`).
* **Capa de Dominio / Modelos (`model/` y `dto/`)**: Define las entidades de datos mapeadas mediante Hibernate/JPA (`Usuario`, `ElementoArmario`) y los objetos de transferencia de datos (DTOs) optimizados para el tráfico de red (`PrendaAnalisisDTO`, `OutfitRecomendacionDTO`, `UsuarioResponseDTO`).
* **Capa de Manejo de Excepciones (`exception/`)**: Implementa un interceptor global de errores (`GlobalExceptionHandler`) que homogeneiza las respuestas de error de la API ante fallas en tiempo de ejecución o validaciones.

## Módulos y Servicios Clave

### 1. Motor de Recomendación Inteligente (`OutfitRecommenderService`)
A través de la abstracción `ChatClient` de Spring AI, este servicio implementa una lógica predictiva de moda:
* Transforma la colección de prendas del usuario en descripciones normalizadas.
* Diseña y procesa prompts semánticos estructurados que evalúan las variables climáticas (condición del cielo y temperatura en grados).
* Aplica restricciones deterministas estrictas obligando al modelo a retornar exactamente tres combinaciones viables utilizando exclusivamente el inventario real disponible, mapeando directamente el resultado estructurado en una lista parametrizada de `OutfitRecomendacionDTO`.

### 2. Procesamiento de Visión Artificial Computacional
El servicio de recomendación integra capacidades multi-modales para automatizar el alta de inventario:
* Realiza la ingesta y lectura de flujos binarios de imágenes (`InputStream`) desde el almacenamiento en la nube a través de URIs.
* Infiere de manera dinámica el tipo MIME del archivo multimedia (soporta formatos PNG, JPEG y WEBP).
* Envía la carga útil binaria encapsulada al modelo de visión artificial para extraer de manera automatizada dos atributos críticos: `categoria` (restringido estrictamente a valores paramétricos: *Camiseta, Pantalon, Calzado*) y `color` descriptivo en idioma español.

### 3. Middleware de Seguridad y Configuración de Firebase (`FirebaseConfig`)
* **Inicialización Segura**: Carga y procesa las credenciales de la cuenta de servicio de Google (`firebase-service-account.json`) mediante flujos de recursos en el arranque de la aplicación (`@PostConstruct`).
* **Control de Concurrencia**: Valida el estado de las instancias activas de `FirebaseApp` para prevenir excepciones por doble inicialización en el contenedor de Spring.
* **Autenticación**: Provee soporte al interceptor de seguridad para delegar en el SDK Admin la verificación de los JSON Web Tokens (JWT) provistos por el cliente.

## Tecnologías y Librerías Utilizadas

* **Lenguaje de Programación:** Java 17 o superior.
* **Framework Principal:** Spring Boot 3.x.
* **Ecosistema de IA:** Spring AI (Integración nativa con Modelos LLM y de Visión como Gemini/OpenAI).
* **Seguridad:** Firebase Admin SDK.
* **Acceso a Datos:** Spring Data JPA / Hibernate.
* **Gestión de Dependencias:** Maven / Gradle.

## Requisitos de Seguridad

Por motivos de seguridad, las credenciales críticas de infraestructura no se encuentran versionadas en este repositorio.

### 1. Archivo de Credenciales de Firebase
Deberá generar un archivo de clave privada en formato JSON desde la consola de Firebase (Configuración del proyecto > Cuentas de servicio) y ubicarlo exactamente en la siguiente ruta:
`src/main/resources/firebase-service-account.json`


### 2. Configuración de API-KEY
En el archivo `src/main/resources/application.properties` se deverá colocar la API-KEY de Gemini.