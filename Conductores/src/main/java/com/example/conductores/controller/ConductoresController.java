package com.example.conductores.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import com.example.conductores.dto.groups.Guardar;
import com.example.conductores.dto.ConductoresDTO;
import com.example.conductores.dto.groups.Actualizar;
import com.example.conductores.service.ConductorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/conductores")
@Tag(name = "API DE CONDUCTORES", description = "Gestión de conductores")
public class ConductoresController {

    @Autowired
    ConductorService service;

    @GetMapping("/mostrar")
    @Operation(summary = "Mostrar conductores", description = "Muestra todos los conductores registrados")
    public ResponseEntity<?> mostrarConductores() {
        List<ConductoresDTO> usuarios = service.mostrar();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{nombre}")
    @Operation(summary = "Buscar conductor", description = "Busca un conductor usando su nombre")
    public ResponseEntity<?> buscarConductores(@PathVariable String nombre) {
        ConductoresDTO usuarios = service.buscar(nombre);
        return ResponseEntity.ok(usuarios);
    }

    @PostMapping("/guardar")
    @Operation(summary = "Registrar conductores", description = "Guardar nuevos conductores")
    public ResponseEntity<?> guardarConductores(@Validated(Guardar.class) @RequestBody ConductoresDTO dto) {
        service.guardar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("{\"Mensaje\":\"Registro exitoso\"}");
    }

    @PutMapping("/actualizar")
    @Operation(summary = "Actualizar conductores", description = "Actualización el estado de un conductor")
    public ResponseEntity<?> actualizarConductores(@Validated(Actualizar.class) @RequestBody ConductoresDTO dto) {
        service.actualizar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("{\"Mensaje\":\"Actualización exitoso\"}");
    }

    @DeleteMapping
    @Operation(summary = "Eliminar conductores", description = "Elimina conductores del sistema")
    public ResponseEntity<?> eliminarConductores(@RequestParam String nombre) {
        service.eliminar(nombre);
        return ResponseEntity.status(HttpStatus.OK).body("{\"Mensaje\":\"Conductor eliminado exitoso\"}");
    }
}
