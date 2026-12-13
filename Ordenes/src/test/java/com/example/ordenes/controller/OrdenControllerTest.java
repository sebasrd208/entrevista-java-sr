package com.example.ordenes.controller;

import java.util.List;
import java.util.Arrays;
import org.mockito.Mock;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import com.example.ordenes.dto.Estado;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import com.example.ordenes.dto.OrdenDTO;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import org.springframework.http.HttpStatus;
import static org.mockito.Mockito.doNothing;
import org.springframework.http.ResponseEntity;
import com.example.ordenes.service.OrdenService;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class OrdenControllerTest {

    @Mock
    private OrdenService service;

    @InjectMocks
    private OrdenController controller;

    private OrdenDTO ordenDTO;

    @BeforeEach
    void setUp() {

        ordenDTO = new OrdenDTO();

        ordenDTO.setIdOrden("ORD001");
        ordenDTO.setEstado(Estado.EN_TRANSITO);
        ordenDTO.setOrigen("VERACRUZ");
        ordenDTO.setDestino("CDMX");
        ordenDTO.setCreado("2026-01-01");
        ordenDTO.setActualizado("2026-01-02");
    }

    @Test
    void mostrarOrdenes_Exitoso() {

        List<OrdenDTO> ordenes =
                Collections.singletonList(ordenDTO);

        when(service.mostrar()).thenReturn(ordenes);

        ResponseEntity<?> response =
                controller.mostrarOrdenes();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        List<?> resultado = (List<?>) response.getBody();

        assertEquals(1, resultado.size());
        assertEquals(ordenDTO, resultado.get(0));

        verify(service, times(1)).mostrar();
    }

    @Test
    void mostrarOrdenes_ListaVacia() {

        when(service.mostrar())
                .thenReturn(Collections.emptyList());

        ResponseEntity<?> response =
                controller.mostrarOrdenes();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<?> resultado = (List<?>) response.getBody();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(service).mostrar();
    }

    @Test
    void mostrarOrdenes_MultiplesOrdenes() {

        OrdenDTO orden2 = new OrdenDTO();

        orden2.setIdOrden("ORD002");
        orden2.setEstado(Estado.CREADO);
        orden2.setOrigen("PUEBLA");
        orden2.setDestino("OAXACA");

        when(service.mostrar())
                .thenReturn(Arrays.asList(ordenDTO, orden2));

        ResponseEntity<?> response =
                controller.mostrarOrdenes();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<?> resultado = (List<?>) response.getBody();

        assertEquals(2, resultado.size());

        verify(service).mostrar();
    }

    @Test
    void mostrarOrdenes_ErrorServicio() {

        when(service.mostrar())
                .thenThrow(new RuntimeException("Error del servicio"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.mostrarOrdenes()
        );

        assertEquals("Error del servicio", exception.getMessage());

        verify(service).mostrar();
    }

    @Test
    void buscarOrdenes_Exitoso() {

        when(service.buscar("ORD001")).thenReturn(ordenDTO);

        ResponseEntity<?> response =
                controller.buscarOrdenes("ORD001");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(ordenDTO, response.getBody());

        verify(service).buscar("ORD001");
    }

    @Test
    void buscarOrdenes_NoEncontrado() {

        when(service.buscar("ORD999")).thenReturn(null);

        ResponseEntity<?> response =
                controller.buscarOrdenes("ORD999");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(service).buscar("ORD999");
    }

    @Test
    void buscarOrdenes_ErrorServicio() {

        when(service.buscar("ORD001"))
                .thenThrow(new RuntimeException("Error buscando orden"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.buscarOrdenes("ORD001")
        );

        assertEquals("Error buscando orden", exception.getMessage());

        verify(service).buscar("ORD001");
    }

    @Test
    void buscarActualizado_Exitoso() {

        when(service.buscarActualizado("2026-01-02"))
                .thenReturn(ordenDTO);

        ResponseEntity<?> response =
                controller.buscarActualizado("2026-01-02");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(ordenDTO, response.getBody());

        verify(service).buscarActualizado("2026-01-02");
    }

    @Test
    void buscarActualizado_NoEncontrado() {

        when(service.buscarActualizado("2026-05-01"))
                .thenReturn(null);

        ResponseEntity<?> response =
                controller.buscarActualizado("2026-05-01");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void buscarActualizado_ErrorServicio() {

        when(service.buscarActualizado("2026-01-02"))
                .thenThrow(new RuntimeException("Error actualizado"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.buscarActualizado("2026-01-02")
        );

        assertEquals("Error actualizado", exception.getMessage());
    }

    @Test
    void buscarCreado_Exitoso() {

        when(service.buscarCreado("2026-01-01"))
                .thenReturn(ordenDTO);

        ResponseEntity<?> response =
                controller.buscarCreado("2026-01-01");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(ordenDTO, response.getBody());

        verify(service).buscarCreado("2026-01-01");
    }

    @Test
    void buscarCreado_NoEncontrado() {

        when(service.buscarCreado("2026-05-01"))
                .thenReturn(null);

        ResponseEntity<?> response =
                controller.buscarCreado("2026-05-01");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void buscarCreado_ErrorServicio() {

        when(service.buscarCreado("2026-01-01"))
                .thenThrow(new RuntimeException("Error creado"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.buscarCreado("2026-01-01")
        );

        assertEquals("Error creado", exception.getMessage());
    }

    @Test
    void buscarDestino_Exitoso() {

        when(service.buscarDestino("CDMX"))
                .thenReturn(ordenDTO);

        ResponseEntity<?> response =
                controller.buscarDestino("CDMX");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(ordenDTO, response.getBody());

        verify(service).buscarDestino("CDMX");
    }

    @Test
    void buscarDestino_NoEncontrado() {

        when(service.buscarDestino("OAXACA"))
                .thenReturn(null);

        ResponseEntity<?> response =
                controller.buscarDestino("OAXACA");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void buscarDestino_ErrorServicio() {

        when(service.buscarDestino("CDMX"))
                .thenThrow(new RuntimeException("Error destino"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.buscarDestino("CDMX")
        );

        assertEquals("Error destino", exception.getMessage());
    }

    @Test
    void buscarEstado_Exitoso() {

        when(service.buscarEstado(Estado.EN_TRANSITO))
                .thenReturn(ordenDTO);

        ResponseEntity<?> response =
                controller.buscarDestino(Estado.EN_TRANSITO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(ordenDTO, response.getBody());

        verify(service).buscarEstado(Estado.EN_TRANSITO);
    }

    @Test
    void buscarEstado_TodosLosEstados() {

        for (Estado estado : Estado.values()) {

            when(service.buscarEstado(estado))
                    .thenReturn(ordenDTO);

            ResponseEntity<?> response =
                    controller.buscarDestino(estado);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(ordenDTO, response.getBody());
        }

        verify(service, times(Estado.values().length))
                .buscarEstado(any(Estado.class));
    }

    @Test
    void buscarEstado_NoEncontrado() {

        when(service.buscarEstado(Estado.CANCELADO))
                .thenReturn(null);

        ResponseEntity<?> response =
                controller.buscarDestino(Estado.CANCELADO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void buscarEstado_ErrorServicio() {

        when(service.buscarEstado(Estado.CANCELADO))
                .thenThrow(new RuntimeException("Error estado"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.buscarDestino(Estado.CANCELADO)
        );

        assertEquals("Error estado", exception.getMessage());
    }

    @Test
    void buscarOrigen_Exitoso() {

        when(service.buscarOrigen("VERACRUZ"))
                .thenReturn(ordenDTO);

        ResponseEntity<?> response =
                controller.buscarOrigen("VERACRUZ");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(ordenDTO, response.getBody());

        verify(service).buscarOrigen("VERACRUZ");
    }

    @Test
    void buscarOrigen_NoEncontrado() {

        when(service.buscarOrigen("PUEBLA"))
                .thenReturn(null);

        ResponseEntity<?> response =
                controller.buscarOrigen("PUEBLA");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void buscarOrigen_ErrorServicio() {

        when(service.buscarOrigen("VERACRUZ"))
                .thenThrow(new RuntimeException("Error origen"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.buscarOrigen("VERACRUZ")
        );

        assertEquals("Error origen", exception.getMessage());
    }

    @Test
    void guardarOrdenes_Exitoso() {

        doNothing().when(service).guardar(ordenDTO);

        ResponseEntity<?> response =
                controller.guardarOrdenes(ordenDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertEquals(
                "{\"Mensaje\":\"Registro exitoso\"}",
                response.getBody()
        );

        verify(service).guardar(ordenDTO);
    }

    @Test
    void guardarOrdenes_ErrorServicio() {

        doThrow(new RuntimeException("Error al guardar"))
                .when(service).guardar(ordenDTO);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.guardarOrdenes(ordenDTO)
        );

        assertEquals("Error al guardar", exception.getMessage());

        verify(service).guardar(ordenDTO);
    }

    @Test
    void actualizarOrdenes_Exitoso() {

        doNothing().when(service).actualizar(ordenDTO);

        ResponseEntity<?> response =
                controller.actualizarOrdenes(ordenDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertEquals(
                "{\"Mensaje\":\"Actualización exitoso\"}",
                response.getBody()
        );

        verify(service).actualizar(ordenDTO);
    }

    @Test
    void actualizarOrdenes_ErrorServicio() {

        doThrow(new RuntimeException("Error al actualizar"))
                .when(service).actualizar(ordenDTO);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.actualizarOrdenes(ordenDTO)
        );

        assertEquals("Error al actualizar", exception.getMessage());

        verify(service).actualizar(ordenDTO);
    }

    @Test
    void eliminarOrdenes_Exitoso() {

        doNothing().when(service).eliminar("ORD001");

        ResponseEntity<?> response =
                controller.eliminarOrdenes("ORD001");

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(
                "{\"Mensaje\":\"Orden eliminada exitoso\"}",
                response.getBody()
        );

        verify(service).eliminar("ORD001");
    }

    @Test
    void eliminarOrdenes_ErrorServicio() {

        doThrow(new RuntimeException("Error al eliminar"))
                .when(service).eliminar("ORD001");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.eliminarOrdenes("ORD001")
        );

        assertEquals("Error al eliminar", exception.getMessage());

        verify(service).eliminar("ORD001");
    }
}
