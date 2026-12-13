package com.example.asignaciones.models;

import com.example.asignaciones.models.groups.Actualizar;
import com.example.asignaciones.models.groups.Guardar;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrdenDTO {

    @NotBlank(message = "El idOrden es obligatorio", groups = Actualizar.class)
    private String idOrden;

    @NotNull(message = "El estado es obligatorio", groups = Actualizar.class)
    private Estado estado;

    @NotBlank(message = "El origen es obligatorio", groups = Guardar.class)
    private String origen;

    @NotBlank(message = "El destino es obligatorio", groups = Guardar.class)
    private String destino;

    private String creado;
    private String actualizado;
}
