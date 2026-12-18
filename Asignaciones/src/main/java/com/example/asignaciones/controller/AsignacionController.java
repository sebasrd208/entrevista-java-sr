package com.example.asignaciones.controller;

import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import com.example.asignaciones.dto.AsignacionDTO;
import org.springframework.web.multipart.MultipartFile;
import com.example.asignaciones.service.AsignacionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/asignaciones")
@Tag(name = "API DE ASIGNACIONES", description = "Gestión de ordenes asignadas")
public class AsignacionController {

    @Autowired
    AsignacionService service;

    @GetMapping("/mostrar")
    @Operation(summary = "Mostrar ordenes generadas", description = "Muestra todos las ordenes generadas registradas")
    public ResponseEntity<?> mostrar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping(value="/asignar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Asignar orden", description = "Se le asigna una orden a un conductor")
    public ResponseEntity<?> asignar(@RequestParam String idOrden, @RequestParam String nombre, @RequestParam MultipartFile archivo, @RequestParam MultipartFile imagen) throws IOException {
        AsignacionDTO asignacion = service.asignar(idOrden, nombre, archivo, imagen);
        return ResponseEntity.status(HttpStatus.CREATED).body(asignacion);
    }

    @GetMapping("/relacion")
    @Operation(summary = "Mostrar relaciones", description = "Se muestran las relaciones orden-conductor guardadas")
    public ResponseEntity<?> obtenerRelacion(@RequestParam String idOrden) {
        return ResponseEntity.ok(service.obtenerRelacion(idOrden));
    }
}
