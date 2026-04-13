package com.cine.pepito.repository;

import com.cine.pepito.model.Pelicula;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PeliculaRepository extends MongoRepository<Pelicula, String> {

    // Buscar películas que contengan ese texto en el título, ignorando mayúsculas y minúsculas
    List<Pelicula> findByTituloContainingIgnoreCase(String titulo);

    // Buscar por parte del nombre del director (ignorando mayúsculas)
    List<Pelicula> findByDirectorContainingIgnoreCase(String director);

    // Buscar películas de un año exacto
    List<Pelicula> findByAnioEstreno(int anioEstreno);

    // Buscar películas estrenadas entre dos años (ej. para buscar por décadas)
    List<Pelicula> findByAnioEstrenoBetween(int inicio, int fin);


}
