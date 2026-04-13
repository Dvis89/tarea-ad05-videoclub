package com.cine.pepito.service;


import com.cine.pepito.dto.PeliculaRequestDTO;
import com.cine.pepito.model.Pelicula;
import com.cine.pepito.model.Review;
import com.cine.pepito.model.Usuario;
import com.cine.pepito.repository.PeliculaRepository;
import com.cine.pepito.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class PeliculaService {
    private final PeliculaRepository repository;
    private final UsuarioRepository usuarioRepository;



    // CREATE
    public Pelicula crearPelicula(PeliculaRequestDTO dto) {
        Pelicula nuevaPelicula = new Pelicula();
        // Mapeamos (pasamos los datos del DTO a la Entidad)
        nuevaPelicula.setTitulo(dto.getTitulo());
        nuevaPelicula.setDirector(dto.getDirector());
        nuevaPelicula.setAnioEstreno(dto.getAnioEstreno());
        nuevaPelicula.setGanadoraOscar(dto.isGanadoraOscar());
        nuevaPelicula.setUsuarioId(dto.getUsuarioId());
        return repository.save(nuevaPelicula);
    }

    // READ ALL
    public List<Pelicula> obtenerTodas() {
        return repository.findAll();
    }

    // READ ONE
    public Optional<Pelicula> obtenerPorId(String id) {
        return repository.findById(id);
    }

    // UPDATE
    public Pelicula actualizarPelicula(String id, PeliculaRequestDTO dto) {
        // Buscamos si existe. Si no, lanza error
        return repository.findById(id).map(peliculaExistente -> {
            peliculaExistente.setTitulo(dto.getTitulo());
            peliculaExistente.setDirector(dto.getDirector());
            peliculaExistente.setAnioEstreno(dto.getAnioEstreno());
            return repository.save(peliculaExistente);
        }).orElseThrow(() -> new RuntimeException("Película no encontrada"));
    }

    // DELETE
    public void borrarPelicula(String id) {
        repository.deleteById(id);
    }

    // AÑADIR COMENTARIO (Documento anidado)
    public Pelicula agregarComentario(String idPelicula, Review comentario) {

        // A. Comprobamos que el usuario referenciado existe realmente
        Usuario autor = usuarioRepository.findById(comentario.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("El usuario con ID " + comentario.getUsuarioId() + " no existe"));

        // B. Autocompletamos el nombre del usuario en el comentario (Desnormalización)
        comentario.setUsername(autor.getUsername());
        comentario.setFecha(java.time.LocalDateTime.now());

        // C. Guardamos el comentario dentro de la película
        return repository.findById(idPelicula).map(pelicula -> {
            pelicula.getComentarios().add(comentario);
            return repository.save(pelicula);
        }).orElseThrow(() -> new RuntimeException("Película no encontrada"));
    }

    // Método para incrementar el contador de visualizaciones (PATCH)
    public Pelicula incrementarVisualizaciones(String id) {
        return repository.findById(id).map(pelicula -> {
            pelicula.setVisualizaciones(pelicula.getVisualizaciones() + 1);
            return repository.save(pelicula);
        }).orElseThrow(() -> new RuntimeException("Película no encontrada"));
    }

    // --- MÉTODOS DE BÚSQUEDA AVANZADA ---

    public List<Pelicula> buscarPorTitulo(String titulo) {
        return repository.findByTituloContainingIgnoreCase(titulo);
    }

    public List<Pelicula> buscarPorDirector(String director) {
        return repository.findByDirectorContainingIgnoreCase(director);
    }

    public List<Pelicula> buscarPorAnio(int anio) {
        return repository.findByAnioEstreno(anio);
    }

    public List<Pelicula> buscarPorRangoDeAnios(int inicio, int fin) {
        return repository.findByAnioEstrenoBetween(inicio, fin);
    }
}