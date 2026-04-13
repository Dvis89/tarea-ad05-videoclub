package com.cine.pepito.exception; // Ajusta a tu paquete

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Manejo genérico para RuntimeException (Ej: "Película no encontrada" o "Archivo no encontrado")
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> manejarErrores(RuntimeException ex) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("error", "Error procesando la solicitud");
        respuesta.put("mensaje", ex.getMessage());
        respuesta.put("estado", HttpStatus.NOT_FOUND.value()); // 404

        return new ResponseEntity<>(respuesta, HttpStatus.NOT_FOUND);
    }

    // Manejo específico para cuando suben una foto muy pesada (Límites del application.properties)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> manejarArchivoDemasiadoGrande(MaxUploadSizeExceededException ex) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("error", "Archivo demasiado grande");
        respuesta.put("mensaje", "La imagen supera el límite máximo permitido (10MB).");
        respuesta.put("estado", HttpStatus.BAD_REQUEST.value()); // 400

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidaciones(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errores.put(error.getField(), error.getDefaultMessage());
        });
        return new ResponseEntity<>(errores, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> manejarEmailDuplicado(DataIntegrityViolationException ex) {
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("error", "Conflicto de datos");
        respuesta.put("mensaje", "El email ingresado ya se encuentra registrado en el sistema.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }
}