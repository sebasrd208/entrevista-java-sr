package com.example.ordenes.service;

import java.util.List;
import java.util.Arrays;
import org.mockito.Mock;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import com.example.ordenes.dto.Estado;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import com.example.ordenes.dto.OrdenDTO;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import jakarta.persistence.PersistenceException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import com.example.ordenes.repository.OrdenRepository;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
public class OrdenServiceTest {

    @Mock
    private OrdenRepository repository;

    @InjectMocks
    private OrdenService service;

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
    void mostrar_Exitoso() {

        List<OrdenDTO> ordenes =
                Collections.singletonList(ordenDTO);

        when(repository.findAll()).thenReturn(ordenes);

        List<OrdenDTO> resultado = service.mostrar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("ORD001", resultado.get(0).getIdOrden());

        verify(repository, times(1)).findAll();
    }

    @Test
    void mostrar_ListaVacia() {

        when(repository.findAll())
                .thenReturn(Collections.emptyList());

        List<OrdenDTO> resultado = service.mostrar();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository).findAll();
    }

    @Test
    void mostrar_MultiplesOrdenes() {

        OrdenDTO orden2 = new OrdenDTO();

        orden2.setIdOrden("ORD002");
        orden2.setEstado(Estado.CREADO);
        orden2.setOrigen("PUEBLA");
        orden2.setDestino("OAXACA");

        when(repository.findAll())
                .thenReturn(Arrays.asList(ordenDTO, orden2));

        List<OrdenDTO> resultado = service.mostrar();

        assertEquals(2, resultado.size());
        assertEquals("ORD001", resultado.get(0).getIdOrden());
        assertEquals("ORD002", resultado.get(1).getIdOrden());
    }

    @Test
    void mostrar_ErrorPersistenceException() {

        when(repository.findAll())
                .thenThrow(new PersistenceException("Error de BD"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.mostrar()
        );

        assertEquals("Error de BD", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());
    }

    @Test
    void buscar_Exitoso() {

        when(repository.findById("ORD001"))
                .thenReturn(Collections.singletonList(ordenDTO));

        OrdenDTO resultado = service.buscar("ORD001");

        assertNotNull(resultado);
        assertEquals("ORD001", resultado.getIdOrden());
        assertEquals(Estado.EN_TRANSITO, resultado.getEstado());

        verify(repository).findById("ORD001");
    }

    @Test
    void buscar_ListaVacia() {

        when(repository.findById("ORD999"))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.buscar("ORD999")
        );
    }

    @Test
    void buscar_ErrorPersistenceException() {

        when(repository.findById("ORD001"))
                .thenThrow(new PersistenceException("Error buscando orden"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscar("ORD001")
        );

        assertEquals("Error buscando orden", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());
    }

    @Test
    void buscarEstado_Exitoso() {

        when(repository.findByEstado(Estado.EN_TRANSITO))
                .thenReturn(Collections.singletonList(ordenDTO));

        OrdenDTO resultado =
                service.buscarEstado(Estado.EN_TRANSITO);

        assertNotNull(resultado);
        assertEquals(Estado.EN_TRANSITO, resultado.getEstado());

        verify(repository).findByEstado(Estado.EN_TRANSITO);
    }

    @Test
    void buscarEstado_ListaVacia() {

        when(repository.findByEstado(Estado.ENTREGADO))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.buscarEstado(Estado.ENTREGADO)
        );
    }

    @Test
    void buscarEstado_ErrorPersistenceException() {

        when(repository.findByEstado(Estado.CANCELADO))
                .thenThrow(new PersistenceException("Error por estado"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscarEstado(Estado.CANCELADO)
        );

        assertEquals("Error por estado", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());
    }

    @Test
    void buscarOrigen_Exitoso() {

        when(repository.findByOrigen("VERACRUZ"))
                .thenReturn(Collections.singletonList(ordenDTO));

        OrdenDTO resultado = service.buscarOrigen("VERACRUZ");

        assertNotNull(resultado);
        assertEquals("VERACRUZ", resultado.getOrigen());

        verify(repository).findByOrigen("VERACRUZ");
    }

    @Test
    void buscarOrigen_ListaVacia() {

        when(repository.findByOrigen("MONTERREY"))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.buscarOrigen("MONTERREY")
        );
    }

    @Test
    void buscarOrigen_ErrorPersistenceException() {

        when(repository.findByOrigen("VERACRUZ"))
                .thenThrow(new PersistenceException("Error origen"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscarOrigen("VERACRUZ")
        );

        assertEquals("Error origen", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());
    }

    @Test
    void buscarDestino_Exitoso() {

        when(repository.findByDestino("CDMX"))
                .thenReturn(Collections.singletonList(ordenDTO));

        OrdenDTO resultado = service.buscarDestino("CDMX");

        assertNotNull(resultado);
        assertEquals("CDMX", resultado.getDestino());

        verify(repository).findByDestino("CDMX");
    }

    @Test
    void buscarDestino_ListaVacia() {

        when(repository.findByDestino("OAXACA"))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.buscarDestino("OAXACA")
        );
    }

    @Test
    void buscarDestino_ErrorPersistenceException() {

        when(repository.findByDestino("CDMX"))
                .thenThrow(new PersistenceException("Error destino"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscarDestino("CDMX")
        );

        assertEquals("Error destino", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());
    }

    @Test
    void buscarActualizado_Exitoso() {

        when(repository.findByActualizado("2026-01-02"))
                .thenReturn(Collections.singletonList(ordenDTO));

        OrdenDTO resultado =
                service.buscarActualizado("2026-01-02");

        assertNotNull(resultado);
        assertEquals("2026-01-02", resultado.getActualizado());

        verify(repository).findByActualizado("2026-01-02");
    }

    @Test
    void buscarActualizado_ListaVacia() {

        when(repository.findByActualizado("2026-05-01"))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.buscarActualizado("2026-05-01")
        );
    }

    @Test
    void buscarActualizado_ErrorPersistenceException() {

        when(repository.findByActualizado("2026-01-02"))
                .thenThrow(new PersistenceException("Error actualizado"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscarActualizado("2026-01-02")
        );

        assertEquals("Error actualizado", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());
    }

    @Test
    void buscarCreado_Exitoso() {

        when(repository.findByCreado("2026-01-01"))
                .thenReturn(Collections.singletonList(ordenDTO));

        OrdenDTO resultado =
                service.buscarCreado("2026-01-01");

        assertNotNull(resultado);
        assertEquals("2026-01-01", resultado.getCreado());

        verify(repository).findByCreado("2026-01-01");
    }

    @Test
    void buscarCreado_ListaVacia() {

        when(repository.findByCreado("2026-05-01"))
                .thenReturn(Collections.emptyList());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> service.buscarCreado("2026-05-01")
        );
    }

    @Test
    void buscarCreado_ErrorPersistenceException() {

        when(repository.findByCreado("2026-01-01"))
                .thenThrow(new PersistenceException("Error creado"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.buscarCreado("2026-01-01")
        );

        assertEquals("Error creado", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());
    }

    @Test
    void guardar_Exitoso() {

        ordenDTO.setEstado(Estado.ENTREGADO);

        assertDoesNotThrow(() -> service.guardar(ordenDTO));

        assertEquals(Estado.CREADO, ordenDTO.getEstado());

        verify(repository).save(ordenDTO);
    }

    @Test
    void guardar_ErrorPersistenceException() {

        doThrow(new PersistenceException("Error al guardar"))
                .when(repository).save(ordenDTO);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.guardar(ordenDTO)
        );

        assertEquals("Error al guardar", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());

        verify(repository).save(ordenDTO);
    }

    @Test
    void actualizar_Exitoso() {

        assertDoesNotThrow(() -> service.actualizar(ordenDTO));

        verify(repository).update(ordenDTO);
    }

    @Test
    void actualizar_ErrorPersistenceException() {

        doThrow(new PersistenceException("Error al actualizar"))
                .when(repository).update(ordenDTO);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.actualizar(ordenDTO)
        );

        assertEquals("Error al actualizar", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());

        verify(repository).update(ordenDTO);
    }

    @Test
    void eliminar_Exitoso() {

        assertDoesNotThrow(() -> service.eliminar("ORD001"));

        verify(repository).delete("ORD001");
    }

    @Test
    void eliminar_ErrorPersistenceException() {

        doThrow(new PersistenceException("Error al eliminar"))
                .when(repository).delete("ORD001");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.eliminar("ORD001")
        );

        assertEquals("Error al eliminar", exception.getMessage());
        assertInstanceOf(PersistenceException.class,
                exception.getCause());

        verify(repository).delete("ORD001");
    }

}
