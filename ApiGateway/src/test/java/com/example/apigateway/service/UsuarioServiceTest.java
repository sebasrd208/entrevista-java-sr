package com.example.apigateway.service;

import java.util.List;
import org.mockito.Mock;
import java.util.Objects;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import com.example.apigateway.dto.Rol;
import com.example.apigateway.dto.UsuarioDTO;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import com.example.apigateway.repository.UsuariosRepository;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private UsuariosRepository repository;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private UsuarioService service;

    @Test
    void mostrar_DebeRetornarListaDeUsuarios() {
        UsuarioDTO usuario1 = new UsuarioDTO();
        usuario1.setUsuario("usuario1");

        UsuarioDTO usuario2 = new UsuarioDTO();
        usuario2.setUsuario("usuario2");

        List<UsuarioDTO> usuarios = List.of(usuario1, usuario2);

        when(repository.findAll()).thenReturn(usuarios);

        List<UsuarioDTO> resultado = service.mostrar();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertSame(usuarios, resultado);

        verify(repository, times(1)).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void mostrar_DebeRetornarListaVaciaCuandoNoExistenUsuarios() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<UsuarioDTO> resultado = service.mostrar();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository, times(1)).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void mostrarUsuario_DebeRetornarUsuarioCuandoExiste() {
        String username = "sebas";

        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario(username);
        usuario.setNombreCompleto("Sebastian Diaz");
        usuario.setRol(Rol.USER);

        when(repository.findByUsuario(username))
                .thenReturn(List.of(usuario));

        UsuarioDTO resultado = service.mostrarUsuario(username);

        assertNotNull(resultado);
        assertEquals(username, resultado.getUsuario());
        assertEquals("Sebastian Diaz", resultado.getNombreCompleto());
        assertEquals(Rol.USER, resultado.getRol());

        verify(repository, times(1)).findByUsuario(username);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void mostrarUsuario_DebeLanzarExcepcionCuandoNoExisteUsuario() {
        String username = "inexistente";

        when(repository.findByUsuario(username))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.mostrarUsuario(username)
        );

        verify(repository, times(1)).findByUsuario(username);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(encoder);
    }

    @Test
    void modificarPassword_DebeCodificarYActualizarPassword() {
        String username = "sebas";
        String password = "NuevaPassword123";
        String passwordEncoded = "$2a$10$hash";

        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario(username);
        usuario.setPassword("PasswordAnterior");

        when(repository.findByUsuario(username))
                .thenReturn(List.of(usuario));

        when(encoder.encode(password))
                .thenReturn(passwordEncoded);

        service.modificarPassword(username, password);

        assertEquals(passwordEncoded, usuario.getPassword());

        verify(repository, times(1)).findByUsuario(username);
        verify(encoder, times(1)).encode(password);
        verify(repository, times(1)).updatePassword(usuario);
        verifyNoMoreInteractions(repository, encoder);
    }

    @Test
    void borrarUsuario_DebeEliminarUsuario() {
        String username = "sebas";

        service.borrarUsuario(username);

        verify(repository, times(1)).delete(username);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(encoder);
    }

    @Test
    void editar_DebeActualizarUsuario() {
        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario("sebas");
        usuario.setNombreCompleto("Sebastian Diaz");
        usuario.setRol(Rol.USER);

        service.editar(usuario);

        verify(repository, times(1)).update(usuario);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(encoder);
    }

    @Test
    void registrar_DebeAsignarRolUserYGuardarUsuario() {
        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario("sebas");
        usuario.setNombreCompleto("Sebastian Diaz");
        usuario.setRol(Rol.ADMIN);

        service.registrar(usuario);

        assertEquals(Rol.USER, usuario.getRol());

        verify(repository, times(1)).save(usuario);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(encoder);
    }

    @Test
    void loadUserByUsername_DebeRetornarUserDetailsCuandoExisteUsuario() {
        String username = "sebas";
        String password = "$2a$10$hash";

        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuario(username);
        usuario.setPassword(password);
        usuario.setRol(Rol.USER);

        when(repository.findByUsuario(username))
                .thenReturn(List.of(usuario));

        UserDetails resultado = service.loadUserByUsername(username);

        assertNotNull(resultado);
        assertEquals(username, resultado.getUsername());
        assertEquals(password, resultado.getPassword());

        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(authority ->
                        Objects.equals(authority.getAuthority(), "ROLE_USER")));

        verify(repository, times(1)).findByUsuario(username);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(encoder);
    }

    @Test
    void loadUserByUsername_DebeLanzarExcepcionCuandoNoExisteUsuario() {
        UsuarioService spyService = Mockito.spy(service);

        doReturn(null)
                .when(spyService)
                .mostrarUsuario("inexistente");

        assertThrows(
                NullPointerException.class,
                () -> spyService.loadUserByUsername("inexistente")
        );

        verify(spyService, times(1)).mostrarUsuario("inexistente");
        verifyNoInteractions(repository, encoder);
    }
}

