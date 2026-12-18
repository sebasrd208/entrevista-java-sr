package com.example.apigateway.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import com.example.apigateway.dto.UsuarioDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import com.example.apigateway.dto.groups.Guardar;
import com.example.apigateway.dto.groups.Actualizar;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.apigateway.dto.groups.ActualizarPassword;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.apigateway.service.UsuarioService;

@RestController
@RequestMapping("usuarios")
@Tag(name = "API DE USUARIOS", description = "Gestión de usuarios")
public class UsuariosController {

    @Autowired
    UsuarioService service;

    @GetMapping
    @Operation(summary = "Mostrar usuarios", description = "Muestra todos los usuarios registros")
    public ResponseEntity<?> mostrar(){
        List<UsuarioDTO> usuarios = service.mostrar();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("buscar")
    @Operation(summary = "Buscar usuarios", description = "Se buscan usuarios por username")
    public ResponseEntity<?> buscarUsuario(@RequestParam String usuario){
        UsuarioDTO encontrado = service.mostrarUsuario(usuario);
        return ResponseEntity.ok(encontrado);
    }

    @PostMapping("registro")
    @Operation(summary = "Registrar usuarios", description = "Se registran nuevos usuarios")
    public ResponseEntity<?> registrar(@Validated(Guardar.class) @RequestBody UsuarioDTO usuario){
        service.registrar(usuario);
        return ResponseEntity.status(201).body("{\"Mensaje\":\"Registro exitoso\"}");
    }

    @PutMapping("/actualizar-password")
    @Operation(summary = "Actualizar contraseña", description = "Se actualizan las contraseñas de los usuarios")
    public ResponseEntity<?> actualizarPassword(@Validated(ActualizarPassword.class) @RequestParam String username, @RequestParam String password){
        service.modificarPassword(username, password);
        return ResponseEntity.status(HttpStatus.OK).body("{\"Mensaje\":\"Se actualizó la contraseña del usuario "+username+"\"}");
    }

    @PutMapping("/actualizar")
    @Operation(summary = "Actualizar usuarios", description = "Se actualizan usuarios existentes")
    public ResponseEntity<?> actualizar(@Validated(Actualizar.class) @RequestBody UsuarioDTO usuario){
        service.editar(usuario);
        return ResponseEntity.status(HttpStatus.OK).body("{\"Mensaje\":\"Se actualizó la contraseña del usuario "+usuario.getUsuario()+"\"}");
    }

    @DeleteMapping("/eliminar")
    @Operation(summary = "Eliminar usuarios", description = "Se eliminan usuarios")
    public ResponseEntity<?> eliminar(@RequestParam String username) {
        service.borrarUsuario(username);
        return ResponseEntity.status(HttpStatus.CREATED).body("{\"Mensaje\":\"Usuario eliminado de manera exitosa\"}");
    }
}
