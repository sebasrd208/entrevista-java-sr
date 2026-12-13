package com.example.ordenes.controller;

import java.util.List;
import com.example.ordenes.dto.Estado;
import com.example.ordenes.dto.OrdenDTO;
import org.springframework.http.HttpStatus;
import com.example.ordenes.dto.groups.Guardar;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import com.example.ordenes.service.OrdenService;
import com.example.ordenes.dto.groups.Actualizar;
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
@RequestMapping("/ordenes")
@Tag(name = "API DE ORDENES", description = "Gestión de ordenes")
public class OrdenController {

    @Autowired
    OrdenService service;

    @GetMapping("/mostrar")
    @Operation(summary = "Mostrar ordenes", description = "Muestra todos las ordenes registradas")
    public ResponseEntity<?> mostrarOrdenes() {
        List<OrdenDTO> usuarios = service.mostrar();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar orden", description = "Buscamos ordenes por id")
    public ResponseEntity<?> buscarOrdenes(@RequestParam String idOrden) {
        OrdenDTO usuarios = service.buscar(idOrden);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/actualizado/{actualizado}")
    @Operation(summary = "Filtro por actualización", description = "Búsqueda de ordenes por fecha de actualización")
    public ResponseEntity<?> buscarActualizado(@PathVariable String actualizado) {
        OrdenDTO usuarios = service.buscarActualizado(actualizado);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/creado/{creado}")
    @Operation(summary = "Filtro por creación", description = "Búsqueda de ordenes por fecha de creación")
    public ResponseEntity<?> buscarCreado(@PathVariable String creado) {
        OrdenDTO usuarios = service.buscarCreado(creado);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/destino/{destino}")
    @Operation(summary = "Filtro por destino", description = "Búsqueda de ordenes por destino")
    public ResponseEntity<?> buscarDestino(@PathVariable String destino) {
        OrdenDTO usuarios = service.buscarDestino(destino);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Filtro por estado", description = "Búsqueda de ordenes por estado")
    public ResponseEntity<?> buscarDestino(@PathVariable Estado estado) {
        OrdenDTO usuarios = service.buscarEstado(estado);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/origen/{origen}")
    @Operation(summary = "Filtro por creación", description = "Búsqueda de ordenes por origen")
    public ResponseEntity<?> buscarOrigen(@PathVariable String origen) {
        OrdenDTO usuarios = service.buscarOrigen(origen);
        return ResponseEntity.ok(usuarios);
    }

    @PostMapping("/guardar")
    @Operation(summary = "Guardar ordenes", description = "Registro de nuevas ordenes")
    public ResponseEntity<?> guardarOrdenes(@Validated(Guardar.class) @RequestBody OrdenDTO dto) {
        service.guardar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("{\"Mensaje\":\"Registro exitoso\"}");
    }

    @PutMapping("/actualizar")
    @Operation(summary = "Actualizar ordenes", description = "Actualización de estado de ordenes")
    public ResponseEntity<?> actualizarOrdenes(@Validated(Actualizar.class) @RequestBody OrdenDTO dto) {
        service.actualizar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("{\"Mensaje\":\"Actualización exitoso\"}");
    }

    @DeleteMapping
    @Operation(summary = "Eliminar orden", description = "Elimina ordenes del sistema")
    public ResponseEntity<?> eliminarOrdenes(@RequestParam String nombre) {
        service.eliminar(nombre);
        return ResponseEntity.status(HttpStatus.OK).body("{\"Mensaje\":\"Orden eliminada exitoso\"}");
    }
}
