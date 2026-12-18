package com.example.asignaciones.dto;

import lombok.Data;

@Data
public class AsignacionDTO {

    private String idAsignacion;
    private String idOrden;
    private String conductor;
    private String archivo;
    private String imagen;
    private Status status;
}
