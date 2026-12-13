package com.example.conductores.service;

import java.util.List;
import org.mockito.Mock;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doNothing;
import jakarta.persistence.PersistenceException;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.conductores.dto.ConductoresDTO;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import com.example.conductores.repository.ConductoresRepository;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
public class ConductorServiceTest {

    @Mock
    private ConductoresRepository repository;

    @InjectMocks
    private ConductorService service;

    private ConductoresDTO conductor;

    @BeforeEach
    void setUp() {

        conductor = new ConductoresDTO();

        conductor.setIdConductor("1");
        conductor.setNombre("Juan Perez");
        conductor.setLicencia("LIC123");
        conductor.setActivo("1");
    }

    @Test
    void testMostrar() {

        List<ConductoresDTO> conductores =
                Collections.singletonList(conductor);

        when(repository.findAll())
                .thenReturn(conductores);

        List<ConductoresDTO> resultado = service.mostrar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Juan Perez",
                resultado.get(0).getNombre());

        verify(repository).findAll();
    }

    @Test
    void testMostrarSinResultados() {

        when(repository.findAll())
                .thenReturn(Collections.emptyList());

        List<ConductoresDTO> resultado = service.mostrar();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository).findAll();
    }

    @Test
    void testMostrarError() {

        when(repository.findAll())
                .thenThrow(new PersistenceException(
                        "Error al consultar conductores"));

        assertThrows(
                PersistenceException.class,
                () -> service.mostrar()
        );

        verify(repository).findAll();
    }

    @Test
    void testMostrarRetornaNull() {

        when(repository.findAll()).thenReturn(null);

        List<ConductoresDTO> resultado = service.mostrar();

        assertNull(resultado);

        verify(repository).findAll();
    }

    @Test
    void testBuscar() {

        when(repository.findByNombre("Juan Perez"))
                .thenReturn(Collections.singletonList(conductor));

        ConductoresDTO resultado =
                service.buscar("Juan Perez");

        assertNotNull(resultado);
        assertEquals("Juan Perez", resultado.getNombre());
        assertEquals("LIC123", resultado.getLicencia());

        verify(repository).findByNombre("Juan Perez");
    }

    @Test
    void testBuscarError() {

        when(repository.findByNombre("Juan Perez"))
                .thenThrow(new PersistenceException(
                        "Error al buscar conductor"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscar("Juan Perez")
        );

        assertEquals(
                "Error al buscar conductor",
                exception.getMessage()
        );

        assertInstanceOf(
                PersistenceException.class,
                exception.getCause()
        );

        verify(repository).findByNombre("Juan Perez");
    }

    @Test
    void testBuscarSinResultados() {

        when(repository.findByNombre("Inexistente"))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.buscar("Inexistente")
        );

        verify(repository).findByNombre("Inexistente");
    }

    @Test
    void testBuscarRuntimeException() {

        when(repository.findByNombre("Juan"))
                .thenThrow(new RuntimeException("Error inesperado"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscar("Juan")
        );

        assertEquals("Error inesperado", exception.getMessage());
    }

    @Test
    void testGuardar() {

        conductor.setActivo("0");

        doNothing().when(repository).save(conductor);

        assertDoesNotThrow(() -> service.guardar(conductor));

        assertEquals("true", conductor.getActivo());

        verify(repository).save(conductor);
    }

    @Test
    void testGuardarError() {

        doThrow(new PersistenceException(
                "Error al guardar conductor"))
                .when(repository).save(conductor);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.guardar(conductor)
        );

        assertEquals(
                "Error al guardar conductor",
                exception.getMessage()
        );

        assertInstanceOf(
                PersistenceException.class,
                exception.getCause()
        );

        assertEquals("true", conductor.getActivo());

        verify(repository).save(conductor);
    }

    @Test
    void testGuardarDTONull() {

        assertThrows(
                NullPointerException.class,
                () -> service.guardar(null)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void testGuardarRuntimeException() {

        doThrow(new RuntimeException("Error inesperado"))
                .when(repository).save(conductor);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.guardar(conductor)
        );

        assertEquals("Error inesperado", exception.getMessage());
    }

    @Test
    void testActualizarActivo() {

        conductor.setActivo("1");

        doNothing().when(repository).update(conductor);

        assertDoesNotThrow(() -> service.actualizar(conductor));

        assertEquals("true", conductor.getActivo());

        verify(repository).update(conductor);
    }

    @Test
    void testActualizarInactivo() {

        conductor.setActivo("0");

        doNothing().when(repository).update(conductor);

        assertDoesNotThrow(() -> service.actualizar(conductor));

        assertEquals("false", conductor.getActivo());

        verify(repository).update(conductor);
    }

    @Test
    void testActualizarEstadoInvalido() {

        conductor.setActivo("2");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.actualizar(conductor)
        );

        assertEquals(
                "El estado del conductor debe ser 1 o 0",
                exception.getMessage()
        );

        verify(repository, never()).update(any());
    }

    @Test
    void testActualizarError() {

        conductor.setActivo("1");

        doThrow(new PersistenceException(
                "Error al actualizar conductor"))
                .when(repository).update(conductor);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.actualizar(conductor)
        );

        assertEquals(
                "Error al actualizar conductor",
                exception.getMessage()
        );

        assertInstanceOf(
                PersistenceException.class,
                exception.getCause()
        );

        assertEquals("true", conductor.getActivo());

        verify(repository).update(conductor);
    }

    @Test
    void testActualizarEstadoVacio() {

        conductor.setActivo("");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.actualizar(conductor)
        );

        verify(repository, never()).update(any());
    }

    @Test
    void testActualizarDTONull() {

        assertThrows(
                NullPointerException.class,
                () -> service.actualizar(null)
        );

        verify(repository, never()).update(any());
    }

    @Test
    void testActualizarRuntimeException() {

        conductor.setActivo("1");

        doThrow(new RuntimeException("Error inesperado"))
                .when(repository).update(conductor);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.actualizar(conductor)
        );

        assertEquals("Error inesperado", exception.getMessage());
    }

    @Test
    void testActualizarEstadoNull() {

        conductor.setActivo(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.actualizar(conductor)
        );

        assertEquals(
                "El estado del conductor debe ser 1 o 0",
                exception.getMessage()
        );

        verify(repository, never()).update(any());
    }

    @Test
    void testEliminar() {

        String nombre = "Juan Perez";

        doNothing().when(repository).delete(nombre);

        assertDoesNotThrow(() -> service.eliminar(nombre));

        verify(repository).delete(nombre);
    }

    @Test
    void testEliminarError() {

        String nombre = "Juan Perez";

        doThrow(new PersistenceException(
                "Error al eliminar conductor"))
                .when(repository).delete(nombre);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.eliminar(nombre)
        );

        assertEquals(
                "Error al eliminar conductor",
                exception.getMessage()
        );

        assertInstanceOf(
                PersistenceException.class,
                exception.getCause()
        );

        verify(repository).delete(nombre);
    }

    @Test
    void testEliminarNombreNull() {

        assertDoesNotThrow(() -> service.eliminar(null));

        verify(repository).delete(null);
    }

    @Test
    void testEliminarRuntimeException() {

        doThrow(new RuntimeException("Error inesperado"))
                .when(repository).delete("Juan");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.eliminar("Juan")
        );

        assertEquals("Error inesperado", exception.getMessage());
    }
}
