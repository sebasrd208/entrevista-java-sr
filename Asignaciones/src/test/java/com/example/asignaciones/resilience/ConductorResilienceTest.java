package com.example.asignaciones.resilience;

import org.mockito.Mock;
import feign.FeignException;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.asignaciones.feign.ConductorFeign;
import com.example.asignaciones.models.ConductoresDTO;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
public class ConductorResilienceTest {

    @Mock
    private ConductorFeign conductorFeign;

    @InjectMocks
    private ConductorResilience conductorResilience;

    @Test
    void buscar_DebeRetornarConductorCuandoExiste() {
        ConductoresDTO conductor = mock(ConductoresDTO.class);

        when(conductorFeign.buscar("Sebastian")).thenReturn(conductor);

        ConductoresDTO resultado = conductorResilience.buscar("Sebastian");

        assertSame(conductor, resultado);
        verify(conductorFeign).buscar("Sebastian");
    }

    @Test
    void buscar_DebeRetornarNullCuandoNoEncuentraConductor() {
        FeignException.NotFound exception = mock(FeignException.NotFound.class);

        when(conductorFeign.buscar("Sebastian")).thenThrow(exception);

        ConductoresDTO resultado = conductorResilience.buscar("Sebastian");

        assertNull(resultado);
        verify(conductorFeign).buscar("Sebastian");
    }

    @Test
    void fallbackBuscar_DebeLanzarExcepcionCuandoServicioNoEstaDisponible() {
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductorResilience.fallbackBuscar(
                        "Sebastian", new RuntimeException("Error de conexión"))
        );

        assertEquals(
                "El servicio de Conductores no esta disponible",
                exception.getMessage()
        );
    }

    @Test
    void actualizar_DebeInvocarFeignCorrectamente() {
        ConductoresDTO conductor = mock(ConductoresDTO.class);

        assertDoesNotThrow(() -> conductorResilience.actualizar(conductor));

        verify(conductorFeign).actualizar(conductor);
    }

    @Test
    void actualizar_DebeLanzarExcepcionCuandoNoEncuentraConductor() {
        ConductoresDTO conductor = mock(ConductoresDTO.class);
        FeignException.NotFound exception = mock(FeignException.NotFound.class);

        doThrow(exception).when(conductorFeign).actualizar(conductor);

        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> conductorResilience.actualizar(conductor)
        );

        assertEquals("Error al actualizar", resultado.getMessage());
        verify(conductorFeign).actualizar(conductor);
    }

    @Test
    void fallbackActualizar_DebeLanzarExcepcionCuandoServicioNoEstaDisponible() {
        ConductoresDTO conductor = mock(ConductoresDTO.class);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductorResilience.fallbackActualizar(
                        conductor, new RuntimeException("Error de conexión"))
        );

        assertEquals(
                "El servicio de Conductores no esta disponible",
                exception.getMessage()
        );
    }
}
