package com.example.apigateway.controller;

import java.util.List;
import org.mockito.Mock;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import com.example.apigateway.dto.Rol;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.springframework.http.HttpStatus;
import com.example.apigateway.dto.UsuarioDTO;
import org.springframework.http.ResponseEntity;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.EntityNotFoundException;
import com.example.apigateway.service.UsuarioService;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class UsuariosControllerTest {

    @Mock
    private UsuarioService service;

    @InjectMocks
    private UsuariosController controller;

    @Test
    void mostrarUsuarios_DebeRetornarListaConStatus200() {
        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario("Erick");

        List<UsuarioDTO> lista = List.of(usuario);

        when(service.mostrar()).thenReturn(lista);
        ResponseEntity<?> respuesta = controller.mostrar();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(lista, respuesta.getBody());

        verify(service, times(1)).mostrar();
        verifyNoMoreInteractions(service);
    }

    @Test
    void mostrar_DebeRetornarListaVaciaConStatus200() {
        List<UsuarioDTO> lista = Collections.emptyList();

        when(service.mostrar()).thenReturn(lista);

        ResponseEntity<?> respuesta = controller.mostrar();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertTrue(((List<?>) respuesta.getBody()).isEmpty());

        verify(service, times(1)).mostrar();
        verifyNoMoreInteractions(service);
    }

    @Test
    void buscarUsuario_DebeRetornarUsuarioConStatus200() {
        String username = "Erick";

        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario(username);
        usuario.setNombreCompleto("Erick Diaz");
        usuario.setRol(Rol.USER);

        when(service.mostrarUsuario(username)).thenReturn(usuario);

        ResponseEntity<?> respuesta = controller.buscarUsuario(username);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(usuario, respuesta.getBody());

        verify(service, times(1)).mostrarUsuario(username);
        verifyNoMoreInteractions(service);
    }

    @Test
    void buscarUsuario_DebePropagarExcepcionCuandoNoExisteUsuario() {
        String username = "inexistente";

        when(service.mostrarUsuario(username))
                .thenThrow(new EntityNotFoundException("Usuario no encontrado"));

        EntityNotFoundException excepcion = assertThrows(
                EntityNotFoundException.class,
                () -> controller.buscarUsuario(username)
        );

        assertEquals("Usuario no encontrado", excepcion.getMessage());

        verify(service, times(1)).mostrarUsuario(username);
        verifyNoMoreInteractions(service);
    }

    @Test
    void registrar_DebeRetornarCreatedCuandoRegistraCorrectamente() {
        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario("Sebastian");
        usuario.setNombreCompleto("Sebastian Diaz");
        usuario.setRol(Rol.USER);

        ResponseEntity<?> respuesta = controller.registrar(usuario);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(
                "{\"Mensaje\":\"Registro exitoso\"}",
                respuesta.getBody()
        );

        verify(service, times(1)).registrar(usuario);
        verifyNoMoreInteractions(service);
    }

    @Test
    void actualizarPassword_DebeRetornarOkCuandoActualizaCorrectamente() {
        String username = "Sebastian";
        String password = "249901";

        ResponseEntity<?> respuesta =
                controller.actualizarPassword(username, password);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(
                "{\"Mensaje\":\"Se actualizó la contraseña del usuario "
                        + username + "\"}",
                respuesta.getBody()
        );

        verify(service, times(1))
                .modificarPassword(username, password);

        verifyNoMoreInteractions(service);
    }

    @Test
    void actualizar_DebeRetornarOkCuandoActualizaCorrectamente() {
        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario("Erika");

        ResponseEntity<?> respuesta = controller.actualizar(usuario);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(
                "{\"Mensaje\":\"Se actualizó la contraseña del usuario Erika\"}",
                respuesta.getBody()
        );

        verify(service, times(1)).editar(usuario);
        verifyNoMoreInteractions(service);
    }

    @Test
    void eliminar_DebeRetornarCreatedCuandoEliminaCorrectamente() {
        String username = "Erika";

        ResponseEntity<?> respuesta = controller.eliminar(username);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(
                "{\"Mensaje\":\"Usuario eliminado de manera exitosa\"}",
                respuesta.getBody()
        );

        verify(service, times(1)).borrarUsuario(username);
        verifyNoMoreInteractions(service);
    }
}
