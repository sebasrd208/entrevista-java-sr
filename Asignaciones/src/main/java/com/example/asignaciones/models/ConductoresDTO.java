package com.example.asignaciones.models;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConductoresDTO {

    private String idConductor;
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    @NotBlank(message = "La licencia es obligatoria")
    private String licencia;
    @NotBlank(message = "El estado es obligatorio")
    private String activo;
}
