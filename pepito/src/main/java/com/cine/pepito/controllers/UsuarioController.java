package com.cine.pepito.controllers;

import com.cine.pepito.dto.UsuarioRequestDTO;
import com.cine.pepito.model.Pelicula;
import com.cine.pepito.model.Usuario;
import com.cine.pepito.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService service;

    @PostMapping
    public ResponseEntity<Usuario> crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        return new ResponseEntity<>(service.crearUsuario(dto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        return ResponseEntity.ok(service.obtenerTodos());
    }

    // Endpoint para la referencia cruzada (POST /api/usuarios/123/favoritas/456).
    @PostMapping("/{idUsuario}/favoritas/{idPelicula}")
    public ResponseEntity<Usuario> marcarComoFavorita(
            @PathVariable String idUsuario,
            @PathVariable String idPelicula) {
        return ResponseEntity.ok(service.agregarPeliculaFavorita(idUsuario, idPelicula));
    }

    // Endpoint para pedir los datos completos de las favoritas
    @GetMapping("/{id}/favoritas")
    public ResponseEntity<List<Pelicula>> verFavoritas(@PathVariable String id) {
        return ResponseEntity.ok(service.obtenerPeliculasFavoritas(id));
    }
}