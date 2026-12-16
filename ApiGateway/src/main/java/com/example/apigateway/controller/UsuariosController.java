package com.example.apigateway.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import com.example.apigateway.entity.Usuario;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import com.example.apigateway.service.UsuarioService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.apigateway.exception.UsuarioNoEncontradoException;

@RestController
@RequestMapping("usuarios")
@Tag(name = "API DE USUARIOS", description = "Gestión de usuarios")
public class UsuariosController {

    @Autowired
    UsuarioService service;

    @GetMapping
    @Operation(summary = "Mostrar usuarios", description = "Muestra todos los usuarios registros")
    public ResponseEntity<?> mostrar(){
        try{
            List<Usuario> usuarios = service.mostrar();
            return ResponseEntity.ok(usuarios);
        }catch(Exception s){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(s.getCause().getMessage().lines().findFirst().orElse("").trim());
        }
    }

    @GetMapping("buscar")
    @Operation(summary = "Buscar usuarios", description = "Se buscan usuarios por username")
    public ResponseEntity<?> buscarUsuario(@RequestParam String usuario){
        try{
            Usuario encontrado = service.mostrarUsuario(usuario);
            return ResponseEntity.ok(encontrado);
        }catch (UsuarioNoEncontradoException s){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(s.getCause().getMessage().lines().findFirst().orElse("").trim());
        }
    }

    @PostMapping("registro")
    @Operation(summary = "Registrar usuarios", description = "Se registran nuevos usuarios")
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario){
        try {
            service.registrar(usuario);
            return ResponseEntity.status(201).body("{\"Mensaje\":\"Registro exitoso\"}");
        }catch(RuntimeException s){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(s.getMessage().lines().findFirst().orElse("").trim());
        }
    }

    @PutMapping("/actualizar-password")
    @Operation(summary = "Actualizar contraseña", description = "Se actualizan las contraseñas de los usuarios")
    public ResponseEntity<?> actualizarPassword(@RequestParam String username, @RequestParam String password){
        try {
            service.modificarPassword(username, password);
            return ResponseEntity.status(HttpStatus.OK).body("{\"Mensaje\":\"Se actualizó la contraseña del usuario "+username+"\"}");
        } catch (RuntimeException s) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(s.getMessage().lines().findFirst().orElse("").trim());
        }
    }

    @PutMapping("/actualizar")
    @Operation(summary = "Actualizar usuarios", description = "Se actualizan usuarios existentes")
    public ResponseEntity<?> actualizar(@RequestBody Usuario usuario){
        try {
            service.editar(usuario);
            return ResponseEntity.status(HttpStatus.OK).body("{\"Mensaje\":\"Se actualizó la contraseña del usuario "+usuario.getUsername()+"\"}");
        } catch (RuntimeException s) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(s.getMessage().lines().findFirst().orElse("").trim());
        }
    }

    @DeleteMapping("/eliminar")
    @Operation(summary = "Eliminar usuarios", description = "Se eliminan usuarios")
    public ResponseEntity<?> eliminar(@RequestParam String username) {
        try {
            service.borrarUsuario(username);
            return ResponseEntity.status(HttpStatus.CREATED).body("{\"Mensaje\":\"Usuario eliminado de manera exitosa\"}");
        } catch (RuntimeException s) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(s.getMessage().lines().findFirst().orElse("").trim());
        }
    }
}
