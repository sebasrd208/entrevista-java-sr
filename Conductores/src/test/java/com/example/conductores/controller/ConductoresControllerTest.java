package com.example.conductores.controller;

import java.util.List;
import org.mockito.Mock;
import java.util.Arrays;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import org.springframework.http.HttpStatus;
import static org.mockito.Mockito.doNothing;
import org.springframework.http.ResponseEntity;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.conductores.dto.ConductoresDTO;
import org.junit.jupiter.api.extension.ExtendWith;
import com.example.conductores.service.ConductorService;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class ConductoresControllerTest {

    @Mock
    private ConductorService service;

    @InjectMocks
    private ConductoresController controller;

    private ConductoresDTO conductorDTO;

    @BeforeEach
    void setUp() {

        conductorDTO = new ConductoresDTO();
    }

    @Test
    void mostrarConductores_Exitoso() {

        List<ConductoresDTO> conductores =
                Collections.singletonList(conductorDTO);

        when(service.mostrar()).thenReturn(conductores);

        ResponseEntity<?> response =
                controller.mostrarConductores();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        List<?> resultado = (List<?>) response.getBody();

        assertEquals(1, resultado.size());
        assertEquals(conductorDTO, resultado.get(0));

        verify(service, times(1)).mostrar();
    }

    @Test
    void mostrarConductores_ListaVacia() {

        when(service.mostrar())
                .thenReturn(Collections.emptyList());

        ResponseEntity<?> response =
                controller.mostrarConductores();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<?> resultado = (List<?>) response.getBody();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(service).mostrar();
    }

    @Test
    void mostrarConductores_MultiplesConductores() {

        ConductoresDTO conductor2 = new ConductoresDTO();

        when(service.mostrar())
                .thenReturn(Arrays.asList(conductorDTO, conductor2));

        ResponseEntity<?> response =
                controller.mostrarConductores();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<?> resultado = (List<?>) response.getBody();

        assertEquals(2, resultado.size());

        verify(service).mostrar();
    }

    @Test
    void mostrarConductores_ErrorServicio() {

        when(service.mostrar())
                .thenThrow(new RuntimeException("Error del servicio"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.mostrarConductores()
        );

        assertEquals("Error del servicio", exception.getMessage());

        verify(service).mostrar();
    }

    @Test
    void buscarConductores_Exitoso() {

        when(service.buscar("Juan"))
                .thenReturn(conductorDTO);

        ResponseEntity<?> response =
                controller.buscarConductores("Juan");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(conductorDTO, response.getBody());

        verify(service).buscar("Juan");
    }

    @Test
    void buscarConductores_NoEncontrado() {

        when(service.buscar("Desconocido"))
                .thenReturn(null);

        ResponseEntity<?> response =
                controller.buscarConductores("Desconocido");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(service).buscar("Desconocido");
    }

    @Test
    void buscarConductores_ErrorServicio() {

        when(service.buscar("Juan"))
                .thenThrow(new RuntimeException("Error buscando conductor"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.buscarConductores("Juan")
        );

        assertEquals("Error buscando conductor",
                exception.getMessage());

        verify(service).buscar("Juan");
    }

    @Test
    void guardarConductores_Exitoso() {

        doNothing().when(service).guardar(conductorDTO);

        ResponseEntity<?> response =
                controller.guardarConductores(conductorDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertEquals(
                "{\"Mensaje\":\"Registro exitoso\"}",
                response.getBody()
        );

        verify(service).guardar(conductorDTO);
    }

    @Test
    void guardarConductores_ErrorServicio() {

        doThrow(new RuntimeException("Error al guardar conductor"))
                .when(service).guardar(conductorDTO);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.guardarConductores(conductorDTO)
        );

        assertEquals("Error al guardar conductor",
                exception.getMessage());

        verify(service).guardar(conductorDTO);
    }

    @Test
    void actualizarConductores_Exitoso() {

        doNothing().when(service).actualizar(conductorDTO);

        ResponseEntity<?> response =
                controller.actualizarConductores(conductorDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertEquals(
                "{\"Mensaje\":\"Actualización exitoso\"}",
                response.getBody()
        );

        verify(service).actualizar(conductorDTO);
    }

    @Test
    void actualizarConductores_ErrorServicio() {

        doThrow(new RuntimeException("Error al actualizar conductor"))
                .when(service).actualizar(conductorDTO);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.actualizarConductores(conductorDTO)
        );

        assertEquals("Error al actualizar conductor",
                exception.getMessage());

        verify(service).actualizar(conductorDTO);
    }

    @Test
    void eliminarConductores_Exitoso() {

        doNothing().when(service).eliminar("Juan");

        ResponseEntity<?> response =
                controller.eliminarConductores("Juan");

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(
                "{\"Mensaje\":\"Conductor eliminado exitoso\"}",
                response.getBody()
        );

        verify(service).eliminar("Juan");
    }

    @Test
    void eliminarConductores_ErrorServicio() {

        doThrow(new RuntimeException("Error al eliminar conductor"))
                .when(service).eliminar("Juan");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.eliminarConductores("Juan")
        );

        assertEquals("Error al eliminar conductor",
                exception.getMessage());

        verify(service).eliminar("Juan");
    }
}
