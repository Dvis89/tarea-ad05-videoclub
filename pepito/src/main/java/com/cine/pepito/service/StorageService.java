package com.cine.pepito.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;

public interface StorageService {
    void init(); // Para crear la carpeta al arrancar
    String store(MultipartFile file); // Para guardar el archivo
    Path load(String filename); // Para obtener la ruta de un archivo
    Resource loadAsResource(String filename); // Para descargar/ver el archivo
    void delete(String filename); // Para borrarlo
}