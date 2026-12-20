package com.example.asignaciones.resilience;

import org.mockito.Mock;
import feign.FeignException;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import com.example.asignaciones.models.OrdenDTO;
import com.example.asignaciones.feign.OrdenFeign;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
public class OrdenResilienceTest {

    @Mock
    private OrdenFeign ordenFeign;

    @InjectMocks
    private OrdenResilience ordenResilience;

    @Test
    void buscar_DebeRetornarOrdenCuandoExiste() {
        OrdenDTO orden = mock(OrdenDTO.class);

        when(ordenFeign.buscar("123")).thenReturn(orden);

        OrdenDTO resultado = ordenResilience.buscar("123");

        assertSame(orden, resultado);
        verify(ordenFeign).buscar("123");
    }

    @Test
    void buscar_DebeRetornarNullCuandoNoEncuentraOrden() {
        FeignException.NotFound exception = mock(FeignException.NotFound.class);

        when(ordenFeign.buscar("123")).thenThrow(exception);

        OrdenDTO resultado = ordenResilience.buscar("123");

        assertNull(resultado);
        verify(ordenFeign).buscar("123");
    }

    @Test
    void fallbackBuscar_DebeLanzarExcepcionCuandoServicioNoEstaDisponible() {
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> ordenResilience.fallbackBuscar(
                        "123", new RuntimeException("Error de conexión"))
        );

        assertEquals(
                "El servicio de Ordenes no esta disponible",
                exception.getMessage()
        );
    }

    @Test
    void actualizar_DebeInvocarFeignCorrectamente() {
        OrdenDTO orden = mock(OrdenDTO.class);

        assertDoesNotThrow(() -> ordenResilience.actualizar(orden));

        verify(ordenFeign).actualizar(orden);
    }

    @Test
    void actualizar_DebeLanzarExcepcionCuandoNoEncuentraOrden() {
        OrdenDTO orden = mock(OrdenDTO.class);
        FeignException.NotFound exception = mock(FeignException.NotFound.class);

        doThrow(exception).when(ordenFeign).actualizar(orden);

        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> ordenResilience.actualizar(orden)
        );

        assertEquals("Error al actualizar", resultado.getMessage());
        verify(ordenFeign).actualizar(orden);
    }

    @Test
    void fallbackActualizar_DebeLanzarExcepcionCuandoServicioNoEstaDisponible() {
        OrdenDTO orden = mock(OrdenDTO.class);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> ordenResilience.fallbackActualizar(
                        orden, new RuntimeException("Error de conexión"))
        );

        assertEquals(
                "El servicio de Conductores no esta disponible",
                exception.getMessage()
        );
    }
}
