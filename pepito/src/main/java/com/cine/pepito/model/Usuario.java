package com.cine.pepito.model;

import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "usuarios") // Le dice a Spring que esto es una colección de MongoDB
public class Usuario {

    @Id
    private String id;
    private String username;
    @Indexed(unique = true)
    private String email;

     //REFERENCIA CRUZADA: Solo guarda los ID de las películas, no la película entera.
     //Se omite @DBRef para evitar consultas N+1. La referencia manual (solo IDs) optimiza el rendimiento y tamaño en Mongo.
    private List<String> peliculasFavoritasIds = new ArrayList<>();

    // Usando @DBRef
//    @org.springframework.data.mongodb.core.mapping.DBRef
//    private List<Pelicula> peliculasFavoritas = new ArrayList<>();


}