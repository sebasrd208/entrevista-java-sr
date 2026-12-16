package com.example.apigateway.controller;

import com.example.apigateway.entity.Rol;
import com.example.apigateway.entity.Usuario;
import com.example.apigateway.exception.UsuarioExistenteException;
import com.example.apigateway.exception.UsuarioNoEncontradoException;
import com.example.apigateway.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class UsuariosControllerTest {

    @Mock
    UsuarioService service;

    @InjectMocks
    UsuariosController controller;

    @Test
    void mostrarUsuarios_debeRetornarListaConStatus200() {

        List<Usuario> lista = List.of(new Usuario());
        when(service.mostrar()).thenReturn(lista);

        ResponseEntity<?> respuesta = controller.mostrar();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(lista, respuesta.getBody());

        verify(service).mostrar();
    }

    @Test
    void mostrar_debeRetornarListaVaciaConStatus200() {

        List<Usuario> lista = List.of();

        when(service.mostrar()).thenReturn(lista);

        ResponseEntity<?> respuesta = controller.mostrar();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(lista, respuesta.getBody());

        assertNotNull(respuesta.getBody());

        assertTrue(
                ((List<?>) respuesta.getBody()).isEmpty(),
                "La lista está vacía"
        );

        verify(service).mostrar();
    }

    @Test
    void buscarUsuario_debeRetornarUsuarioConStatus200() {

        Usuario dto=new Usuario();
        String usuario = "Erick";

        when(service.mostrarUsuario(usuario))
                .thenReturn(dto);

        ResponseEntity<?> respuesta = controller.buscarUsuario(usuario);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(dto, respuesta.getBody());

        verify(service).mostrarUsuario(usuario);
    }

    @Test
    void buscarUsuario_debeRetornarUsuarioNoEncontrado() {

        List<Usuario> lista = List.of();

        when(service.mostrar()).thenReturn(lista);

        ResponseEntity<?> respuesta = controller.mostrar();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(lista, respuesta.getBody());

        assertNotNull(respuesta.getBody());

        assertTrue(
                ((List<?>) respuesta.getBody()).isEmpty(),
                "La lista está vacía"
        );

        verify(service).mostrar();
    }

    @Test
    void registrar_debeRetornarCreatedSiInsertaCorrectamente() {

        Usuario dto = new Usuario();
        dto.setUsername("Sebastián");
        dto.setNombreCompleto("Sebastián Díaz");
        dto.setRol(Rol.USER);

        when(service.registrar(dto))
                .thenReturn(dto);

        ResponseEntity<?> respuesta = controller.registrar(dto);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(
                "{\"Mensaje\":\"Registro exitoso\"}",
                respuesta.getBody()
        );

        verify(service).registrar(dto);
    }

    @Test
    void actualizarPassword_debeRetornarCreatedSiActualizoPasswordCorrectamente() {

        String username = "Sebastián";
        String password = "249901";

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(password);

        when(service.modificarPassword(username, password))
                .thenReturn(usuario);

        ResponseEntity<?> respuesta =
                controller.actualizarPassword(username, password);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(
                "{\"Mensaje\":\"Se actualizó la contraseña del usuario " + username + "\"}",
                respuesta.getBody()
        );

        verify(service).modificarPassword(username, password);
    }

    @Test
    void actualizar_debeRetornarOkSiActualizaCorrectamente() {

        Usuario usuario = new Usuario();
        usuario.setUsername("Erika");

        when(service.editar(usuario))
                .thenReturn(usuario);

        ResponseEntity<?> respuesta = controller.actualizar(usuario);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(
                "{\"Mensaje\":\"Se actualizó la contraseña del usuario Erika\"}",
                respuesta.getBody()
        );

        verify(service).editar(usuario);
    }

    @Test
    void eliminar_debeRetornarCreatedSiEliminaCorrectamente() {

        String username = "Erika";

        doNothing()
                .when(service)
                .borrarUsuario(username);

        ResponseEntity<?> respuesta =
                controller.eliminar(username);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(
                "{\"Mensaje\":\"Usuario eliminado de manera exitosa\"}",
                respuesta.getBody()
        );

        verify(service).borrarUsuario(username);
    }

}
