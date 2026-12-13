package com.example.conductores.dto;

import com.example.conductores.dto.groups.Actualizar;
import com.example.conductores.dto.groups.Guardar;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConductoresDTO {

    private String idConductor;
    @NotBlank(message = "El nombre es obligatorio", groups = {Guardar.class, Actualizar.class})
    private String nombre;
    @NotBlank(message = "La licencia es obligatoria", groups = Guardar.class)
    private String licencia;
    @NotBlank(message = "El estado es obligatorio", groups = {Guardar.class, Actualizar.class})
    private String activo;
}
