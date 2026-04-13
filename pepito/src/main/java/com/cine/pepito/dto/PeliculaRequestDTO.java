package com.cine.pepito.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PeliculaRequestDTO {

    @NotBlank(message = "El título no puede estar vacío")
    private String titulo;
    @NotBlank(message = "El director es obligatorio")
    private String director;
    @Min(value = 1895, message = "El año de estreno debe ser válido (mayor a 1895)")
    private int anioEstreno;

    //Implementación para React
    private boolean ganadoraOscar;
    @NotBlank(message = "Debe seleccionar un usuario creador")
    private String usuarioId;
}
