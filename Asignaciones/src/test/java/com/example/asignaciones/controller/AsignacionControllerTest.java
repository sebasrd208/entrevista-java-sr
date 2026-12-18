package com.example.asignaciones.controller;

import java.util.Map;
import java.util.List;
import org.mockito.Mock;
import java.util.HashMap;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.example.asignaciones.dto.AsignacionDTO;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
//import com.example.asignaciones.entity.Asignacion;
import org.springframework.mock.web.MockMultipartFile;
import com.example.asignaciones.service.AsignacionService;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class AsignacionControllerTest {

    @Mock
    private AsignacionService service;

    @InjectMocks
    private AsignacionController controller;

    @Test
    void mostrar_DebeRetornarListaDeAsignaciones() {

        List<AsignacionDTO> asignaciones = List.of(
                new AsignacionDTO(),
                new AsignacionDTO()
        );

        when(service.listar()).thenReturn(asignaciones);

        ResponseEntity<?> response = controller.mostrar();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(asignaciones, response.getBody());

        verify(service).listar();
    }

    @Test
    void asignar_DatosValidos_DebeRetornarCreated() throws Exception {

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "documento.pdf",
                "application/pdf",
                "contenido pdf".getBytes()
        );

        MockMultipartFile imagen = new MockMultipartFile(
                "imagen",
                "conductor.png",
                "image/png",
                "contenido imagen".getBytes()
        );

        AsignacionDTO asignacion = new AsignacionDTO();

        when(service.asignar(
                "orden-1",
                "conductor-1",
                archivo,
                imagen
        )).thenReturn(asignacion);

        ResponseEntity<?> response = controller.asignar(
                "orden-1",
                "conductor-1",
                archivo,
                imagen
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(asignacion, response.getBody());

        verify(service).asignar(
                "orden-1",
                "conductor-1",
                archivo,
                imagen
        );
    }

    @Test
    void obtenerRelacion_DatosValidos_DebeRetornarOk() {

        Map<String, Object> relacion = new HashMap<>();

        relacion.put("Asignación", new AsignacionDTO());
        relacion.put("Orden", "Orden encontrada");
        relacion.put("Conductor", "Conductor encontrado");

        when(service.obtenerRelacion("orden-1"))
                .thenReturn(relacion);

        ResponseEntity<?> response =
                controller.obtenerRelacion("orden-1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(relacion, response.getBody());

        verify(service).obtenerRelacion("orden-1");
    }
}

