package com.cine.pepito.controllers;


import com.cine.pepito.dto.PeliculaRequestDTO;
import com.cine.pepito.model.Pelicula;
import com.cine.pepito.model.Review;
import com.cine.pepito.repository.PeliculaRepository;
import com.cine.pepito.repository.UsuarioRepository;
import com.cine.pepito.service.PeliculaService;
import com.cine.pepito.service.StorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
@RestController
@RequestMapping("/api/peliculas")
@RequiredArgsConstructor
public class PeliculaController {

    private final PeliculaService service;

    @Autowired
    private StorageService storageService;

    @Autowired
    private PeliculaRepository peliculaRepository;

    @Autowired
    private ObjectMapper objectMapper; // El "traductor" de JSON de Spring


    // C - CREATE
    @PostMapping
    public ResponseEntity<Pelicula> crear(@Valid @RequestBody PeliculaRequestDTO dto) {
        Pelicula creada = service.crearPelicula(dto);
        return new ResponseEntity<>(creada, HttpStatus.CREATED); // Devuelve HTTP 201
    }

    // POST: Subir la portada y actualizar la ruta en la película
    @PostMapping("/{id}/portada")
    public ResponseEntity<Pelicula> uploadPortada(@PathVariable String id, @RequestParam("file") MultipartFile file) {
        // 1. Buscamos la película en la BD
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Película no encontrada"));

        // 2. Guardamos el archivo físico usando el StorageService
        String nombreFichero = storageService.store(file);

        // 3. Si ya tenía una portada antigua, la borramos para no llenar el disco de basura
        if (pelicula.getRutaPortada() != null) {
            storageService.delete(pelicula.getRutaPortada());
        }

        // 4. Actualizamos la entidad con el nuevo nombre del fichero y guardamos en Mongo
        pelicula.setRutaPortada(nombreFichero);
        return ResponseEntity.ok(peliculaRepository.save(pelicula));
    }

    // POST: Importar desde un archivo JSON
    @PostMapping("/import/json")
    public ResponseEntity<String> importFromJSON(@RequestParam("file") MultipartFile file) {
        try {
            // 1. Leemos el archivo y lo convertimos en una lista de objetos Pelicula
            List<Pelicula> nuevasPeliculas = objectMapper.readValue(
                    file.getInputStream(),
                    new TypeReference<List<Pelicula>>() {
                    }
            );

            // 2. Guardamos todas en la base de datos
            peliculaRepository.saveAll(nuevasPeliculas);

            return ResponseEntity.ok("Importación completada: " + nuevasPeliculas.size() + " películas añadidas.");
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Error al procesar el archivo JSON.");
        }
    }

    // R - READ (Todas)
    @GetMapping
    public ResponseEntity<List<Pelicula>> listarTodas() {
        return ResponseEntity.ok(service.obtenerTodas()); // Devuelve HTTP 200
    }

    // R - READ (Una por ID)
    @GetMapping("/{id}")
    public ResponseEntity<Pelicula> obtenerUna(@PathVariable String id) {
        return service.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build()); // HTTP 404 si no existe
    }

    // GET: Ver/Descargar la portada
    @GetMapping("/{id}/portada")
    public ResponseEntity<Resource> getPortada(@PathVariable String id, HttpServletRequest request) {
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Película no encontrada"));

        if (pelicula.getRutaPortada() == null) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = storageService.loadAsResource(pelicula.getRutaPortada());

        // 1. Intentamos determinar el tipo de archivo (MIME type)
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
            System.out.println("No se pudo determinar el tipo de archivo.");
        }

        // 2. Si no se puede adivinar, usamos un tipo binario genérico por defecto
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        // 3. Devolvemos el archivo con su Content-Type correcto
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    // GET: Exportar todo a JSON
    @GetMapping("/export/json")
    public ResponseEntity<byte[]> exportToJSON() throws IOException {
        // 1. Obtenemos todas las películas de Mongo
        List<Pelicula> lista = peliculaRepository.findAll();

        // 2. Las convertimos a un String JSON "bonito" (pretty print)
        byte[] clienteJsonBytes = objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsBytes(lista);

        // 3. Lo enviamos como un archivo descargable llamado "catalogo.json"
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=catalogo.json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(clienteJsonBytes);
    }

    // U - UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Pelicula> actualizar(@PathVariable String id, @Valid @RequestBody PeliculaRequestDTO dto) {
        try {
            return ResponseEntity.ok(service.actualizarPelicula(id, dto));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // D - DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable String id) {
        service.borrarPelicula(id);
        return ResponseEntity.noContent().build(); // HTTP 204
    }

    // Endpoint para añadir un comentario a una película existente
    @PostMapping("/{id}/comentarios")
    public ResponseEntity<Pelicula> agregarComentario(@PathVariable String id,@Valid @RequestBody Review comentario) {
        try {
            Pelicula actualizada = service.agregarComentario(id, comentario);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }

    }

    // Endpoint para el contador de vistas (PATCH)
    @PatchMapping("/{id}/contador")
    public ResponseEntity<Pelicula> incrementarContador(@PathVariable String id) {
        return ResponseEntity.ok(service.incrementarVisualizaciones(id));
    }

    // Busquedas avanzadas
    @GetMapping("/buscar")
    public ResponseEntity<List<Pelicula>> buscarPorTitulo(@RequestParam String titulo) {
        return ResponseEntity.ok(service.buscarPorTitulo(titulo));
    }

    @GetMapping("/buscar/director")
    public ResponseEntity<List<Pelicula>> buscarPorDirector(@RequestParam String nombre) {
        List<Pelicula> peliculas = service.buscarPorDirector(nombre);
        return ResponseEntity.ok(peliculas);
    }

    @GetMapping("/buscar/anio")
    public ResponseEntity<List<Pelicula>> buscarPorAnio(@RequestParam int year) {
        List<Pelicula> peliculas = service.buscarPorAnio(year);
        return ResponseEntity.ok(peliculas);
    }

    @GetMapping("/buscar/rango")
    public ResponseEntity<List<Pelicula>> buscarPorRangoDeAnios(
            @RequestParam int inicio,
            @RequestParam int fin) {
        List<Pelicula> peliculas = service.buscarPorRangoDeAnios(inicio, fin);
        return ResponseEntity.ok(peliculas);
    }
}
