# 🎬 API REST - Archivo de Películas (Tarea AD06)

Esta API REST ha sido desarrollada utilizando **Java Spring Boot** y **MongoDB**. Proporciona un sistema de gestión para un catálogo de películas, implementando buenas prácticas de arquitectura de software, validaciones y un modelo de datos NoSQL robusto.

##  Tecnologías y Arquitectura
# 🎬 API REST - Gestión de Archivo de Películas (Tarea AD06)

Esta API REST ha sido desarrollada utilizando **Java Spring Boot** y **MongoDB**. Proporciona un backend robusto para la gestión de un catálogo de películas y sus usuarios, cumpliendo rigurosamente con todos los requisitos técnicos de la tarea (arquitectura de capas, DTOs, validaciones y modelo de datos NoSQL avanzado).

## 🛠️ Tecnologías y Arquitectura

* **Framework:** Spring Boot 3.x (Java)
* **Base de Datos:** MongoDB (Ejecutado mediante contenedor Docker)
* **Arquitectura:** Patrón multicapa limpio (Controller -> Service -> Repository)
* **Inyección de Dependencias:** Uso de `@RequiredArgsConstructor` (Lombok) para inyección por constructor.
* **Patrón DTO:** Implementación de `PeliculaRequestDTO` y `UsuarioRequestDTO` para aislar el modelo de dominio y proteger la integridad de los datos.
* **Manejo de Errores (Controller Advice):** Captura global de excepciones mediante `@RestControllerAdvice` devolviendo respuestas JSON estructuradas (404 Not Found, 400 Bad Request).
* **Validación de Datos:** Uso de `spring-boot-starter-validation` (`@Valid`, `@NotBlank`, `@Min`) para validar las peticiones antes de procesarlas.

## 📂 Modelo de Datos (NoSQL Avanzado)

El proyecto exprime las capacidades de MongoDB implementando múltiples estrategias de relación de datos:

1. **Colecciones:** Implementación de dos colecciones principales: `peliculas` y `usuarios`.
2. **Documentos Anidados:** Cada película contiene un array de objetos `Review` (comentarios) incrustados dentro del propio documento principal.
3. **Referencias Cruzadas:** * Los usuarios guardan un array de `String` con los IDs de sus películas favoritas (`peliculasFavoritasIds`).
    * **Desnormalización Controlada:** Cuando un usuario crea una reseña (Review), se guarda su `usuarioId` como referencia y se desnormaliza su `username` dentro de la película para optimizar las lecturas, evitando *JOINs* costosos en consultas futuras.

## 🚀 Documentación de Endpoints

La URL base de la aplicación local es: `http://localhost:8080/api`

### 1. Gestión de Películas (`/peliculas`)
* **`GET /peliculas`** : Lista todo el catálogo de películas.
* **`POST /peliculas`** : Crea una nueva película (Requiere DTO válido).
* **`GET /peliculas/{id}`** : Obtiene los detalles de una película específica por su ID, incluyendo sus comentarios anidados.
* **`PUT /peliculas/{id}`** : Actualiza los datos principales de una película (Requiere DTO válido).
* **`DELETE /peliculas/{id}`** : Elimina una película de la base de datos.

### 2. Búsquedas Avanzadas (Spring Data)
* **`GET /peliculas/buscar/director?nombre={texto}`** : Busca películas que contengan el texto indicado en el nombre del director (Case Insensitive).
* **`GET /peliculas/buscar/anio?year={numero}`** : Busca películas por año de estreno exacto.
* **`GET /peliculas/buscar/rango?inicio={num}&fin={num}`** : Filtra el catálogo mostrando películas estrenadas entre dos años específicos.

### 3. Gestión de Usuarios (`/usuarios`)
* **`GET /usuarios`** : Lista todos los usuarios registrados.
* **`POST /usuarios`** : Registra un nuevo usuario (Requiere DTO válido con formato de email correcto).

### 4. Relaciones y Lógica de Negocio
* **`POST /peliculas/{idPelicula}/comentarios`** :
    * **Acción:** Añade una nueva reseña (Documento anidado).
    * **Lógica:** Recibe el `usuarioId`, verifica su existencia en la colección de usuarios, extrae su nombre y lo guarda junto a la valoración en la película.
* **`POST /usuarios/{idUsuario}/favoritas/{idPelicula}`** :
    * **Acción:** Añade una película a la lista de favoritas de un usuario (Referencia cruzada).
    * **Lógica:** Verifica que tanto el usuario como la película existan antes de guardar el ID.