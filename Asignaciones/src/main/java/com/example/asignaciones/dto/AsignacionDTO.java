package com.example.asignaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AsignacionDTO {

    private int idAsignacion;
    @NotBlank(message = "El ID de la orden es obligatorio")
    private String idOrden;
    @NotBlank(message = "El nombre del conductor es obligatorio")
    private String conductor;
    private String archivo;
    private String imagen;
    @NotNull(message = "El estado es obligatorio")
    private Status status;
}
