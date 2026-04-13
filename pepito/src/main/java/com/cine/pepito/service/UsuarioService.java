package com.cine.pepito.service;

import com.cine.pepito.dto.UsuarioRequestDTO;
import com.cine.pepito.model.Pelicula;
import com.cine.pepito.model.Usuario;
import com.cine.pepito.repository.UsuarioRepository;
import com.cine.pepito.repository.PeliculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PeliculaRepository peliculaRepository;


    // Crear un usuario
    public Usuario crearUsuario(UsuarioRequestDTO dto) {
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsername(dto.getUsername());
        nuevoUsuario.setEmail(dto.getEmail());
        return usuarioRepository.save(nuevoUsuario);
    }

    // Listar todos
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    // Referencia Cruzada: Añadir película a favoritas
    public Usuario agregarPeliculaFavorita(String idUsuario, String idPelicula) {
        // Comprueba que la película existe
        if (!peliculaRepository.existsById(idPelicula)) {
            throw new RuntimeException("La película con ID " + idPelicula + " no existe.");
        }

        // Busca el usuario, añade el ID y guarda.
        return usuarioRepository.findById(idUsuario).map(usuario -> {
            // Evita duplicados
            if (!usuario.getPeliculasFavoritasIds().contains(idPelicula)) {
                usuario.getPeliculasFavoritasIds().add(idPelicula);
            }
            return usuarioRepository.save(usuario);
        }).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    //Método para ejemplificar diferencias entre usar la @DBRef y el manejo de datos manual a través de String.
//    public Usuario agregarPeliculaFavorita(String idUsuario, String idPelicula) {
//        // Sacamos el objeto Pelicula entero de la BD
//        com.cine.pepito.model.Pelicula peli = peliculaRepository.findById(idPelicula)
//                .orElseThrow(() -> new RuntimeException("Película no existe."));
//
//        // Se lo metemos al usuario
//        return usuarioRepository.findById(idUsuario).map(usuario -> {
//            // Comprobamos que no esté ya en la lista
//            boolean yaExiste = usuario.getPeliculasFavoritas().stream()
//                    .anyMatch(p -> p.getId().equals(idPelicula));
//
//            if (!yaExiste) {
//                usuario.getPeliculasFavoritas().add(peli);
//            }
//            return usuarioRepository.save(usuario);
//        }).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
//    }

    // Obtener la lista real de películas favoritas de un usuario
    public List<Pelicula> obtenerPeliculasFavoritas(String idUsuario) {
        // Buscamos al usuario
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Usamos findAllById.
        return peliculaRepository.findAllById(usuario.getPeliculasFavoritasIds());
    }
}
