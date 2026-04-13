package com.cine.pepito.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "peliculas") // Le dice a Spring que esto es una colección de MongoDB
public class Pelicula {

    @Id
    private String id;

    private String titulo;
    private String director;
    private int anioEstreno;

    // Documento anidado
    private List<Review> comentarios = new ArrayList<>();

    // Campos para la integración con React
    private boolean ganadoraOscar;

    private int visualizaciones = 0; // Por defecto empieza en 0

    private String usuarioId; // Guardará el ID del Usuario que la creó.

    private String rutaPortada;
    //private List<MultipartFile> files;
}