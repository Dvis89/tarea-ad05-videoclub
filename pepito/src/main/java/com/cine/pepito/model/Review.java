package com.cine.pepito.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Review {
    private String usuarioId;
    private String username;
    private String comentario;
    private int valoracion;
    @JsonFormat(pattern = "dd-MM-yy HH:mm:ss")
    private LocalDateTime fecha = LocalDateTime.now();
}