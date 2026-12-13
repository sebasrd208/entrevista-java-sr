package com.example.ordenes.repository;

import java.util.List;
import java.util.Arrays;
import org.mockito.Mock;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import com.example.ordenes.dto.Estado;
import static org.mockito.Mockito.when;
import com.example.ordenes.dto.OrdenDTO;
import org.junit.jupiter.api.BeforeEach;
import jakarta.persistence.EntityManager;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import com.example.ordenes.values.GeneralValue;
import jakarta.persistence.StoredProcedureQuery;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
public class OrdenRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private StoredProcedureQuery query;

    @InjectMocks
    private OrdenRepository repository;

    private OrdenDTO orden;

    private Object[] resultado;

    @BeforeEach
    void setUp() {

        orden = new OrdenDTO();

        orden.setIdOrden("ORD001");
        orden.setEstado(Estado.CREADO);
        orden.setOrigen("VERACRUZ");
        orden.setDestino("CDMX");
        orden.setCreado("2026-01-01");
        orden.setActualizado("2026-01-02");

        resultado = new Object[]{
                "ORD001",
                "EN_TRANSITO",
                "VERACRUZ",
                "CDMX",
                "2026-01-01",
                "2026-01-02"
        };
    }

    @Test
    void findAll_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(resultado));

        List<OrdenDTO> response = repository.findAll();

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("ORD001", response.get(0).getIdOrden());
        assertEquals(Estado.EN_TRANSITO, response.get(0).getEstado());

        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void findAll_ListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<OrdenDTO> response = repository.findAll();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void findAll_ErrorBaseDatos() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        doThrow(new RuntimeException("Error BD"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.findAll());
    }

    @Test
    void findById_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDEN)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(resultado));

        List<OrdenDTO> response = repository.findById("ORD001");

        assertEquals(1, response.size());
        assertEquals("ORD001", response.get(0).getIdOrden());

        verify(query).setParameter(2, "ORD001");
        verify(query).execute();
    }

    @Test
    void findById_NoEncontrado() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDEN)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertTrue(repository.findById("ORD999").isEmpty());
    }

    @Test
    void findById_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDEN)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.findById("ORD001"));
    }

    @Test
    void findByEstado_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETESTADO)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(resultado));

        List<OrdenDTO> response =
                repository.findByEstado(Estado.EN_TRANSITO);

        assertEquals(1, response.size());

        verify(query).setParameter(2, "EN_TRANSITO");
        verify(query).execute();
    }

    @Test
    void findByEstado_ListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETESTADO)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertTrue(repository.findByEstado(Estado.CREADO).isEmpty());
    }

    @Test
    void findByEstado_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETESTADO)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.findByEstado(Estado.CREADO));
    }

    @Test
    void findByCreado_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCREADO)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(resultado));

        List<OrdenDTO> response =
                repository.findByCreado("2026-01-01");

        assertEquals(1, response.size());

        verify(query).setParameter(2, "2026-01-01");
        verify(query).execute();
    }

    @Test
    void findByCreado_ListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCREADO)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertTrue(repository.findByCreado("2026-01-01").isEmpty());
    }

    @Test
    void findByCreado_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCREADO)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.findByCreado("2026-01-01"));
    }

    @Test
    void findByActualizado_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETACTUALIZADO)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(resultado));

        List<OrdenDTO> response =
                repository.findByActualizado("2026-01-02");

        assertEquals(1, response.size());

        verify(query).setParameter(2, "2026-01-02");
        verify(query).execute();
    }

    @Test
    void findByActualizado_ListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETACTUALIZADO)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertTrue(repository.findByActualizado("2026-01-02").isEmpty());
    }

    @Test
    void findByActualizado_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETACTUALIZADO)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.findByActualizado("2026-01-02"));
    }

    @Test
    void findByOrigen_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORIGEN)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(resultado));

        List<OrdenDTO> response =
                repository.findByOrigen("VERACRUZ");

        assertEquals(1, response.size());

        verify(query).setParameter(2, "VERACRUZ");
        verify(query).execute();
    }

    @Test
    void findByOrigen_ListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORIGEN)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertTrue(repository.findByOrigen("VERACRUZ").isEmpty());
    }

    @Test
    void findByOrigen_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORIGEN)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.findByOrigen("VERACRUZ"));
    }

    @Test
    void findByDestino_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETDESTINO)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(resultado));

        List<OrdenDTO> response =
                repository.findByDestino("CDMX");

        assertEquals(1, response.size());

        verify(query).setParameter(2, "CDMX");
        verify(query).execute();
    }

    @Test
    void findByDestino_ListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETDESTINO)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertTrue(repository.findByDestino("CDMX").isEmpty());
    }

    @Test
    void findByDestino_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETDESTINO)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.findByDestino("CDMX"));
    }

    @Test
    void save_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_SETORDEN)).thenReturn(query);

        assertDoesNotThrow(() -> repository.save(orden));

        verify(query).setParameter(1, "CREADO");
        verify(query).setParameter(2, "VERACRUZ");
        verify(query).setParameter(3, "CDMX");

        verify(query).execute();
    }

    @Test
    void save_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_SETORDEN)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.save(orden));
    }

    @Test
    void update_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_UPDTORDEN)).thenReturn(query);

        assertDoesNotThrow(() -> repository.update(orden));

        verify(query).setParameter(1, "ORD001");
        verify(query).setParameter(2, "CREADO");

        verify(query).execute();
    }

    @Test
    void update_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_UPDTORDEN)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.update(orden));
    }

    @Test
    void delete_Exitoso() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_DELORDEN)).thenReturn(query);

        assertDoesNotThrow(() -> repository.delete("ORD001"));

        verify(query).setParameter(1, "ORD001");
        verify(query).execute();
    }

    @Test
    void delete_Error() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_DELORDEN)).thenReturn(query);

        doThrow(new RuntimeException("Error"))
                .when(query).execute();

        assertThrows(RuntimeException.class,
                () -> repository.delete("ORD001"));
    }

    @Test
    void mapearOrdenes_MultiplesRegistros() {

        Object[] orden1 = {
                "ORD001", "EN_TRANSITO", "VERACRUZ",
                "CDMX", "2026-01-01", "2026-01-02"
        };

        Object[] orden2 = {
                "ORD002", "CREADO", "PUEBLA",
                "OAXACA", "2026-02-01", "2026-02-02"
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Arrays.asList(orden1, orden2));

        List<OrdenDTO> response = repository.findAll();

        assertEquals(2, response.size());
        assertEquals("ORD001", response.get(0).getIdOrden());
        assertEquals("ORD002", response.get(1).getIdOrden());
        assertEquals("PUEBLA", response.get(1).getOrigen());
        assertEquals("OAXACA", response.get(1).getDestino());
    }

    @Test
    void mapearOrdenes_ValoresNulos() {

        Object[] ordenNula = {
                null, "EN_TRANSITO", null,
                null, null, null
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(ordenNula));

        List<OrdenDTO> response = repository.findAll();

        assertEquals(1, response.size());
        assertNull(response.get(0).getIdOrden());
        assertNull(response.get(0).getOrigen());
        assertNull(response.get(0).getDestino());
        assertNull(response.get(0).getCreado());
        assertNull(response.get(0).getActualizado());
    }

    @Test
    void mapearOrdenes_EstadoInvalido() {

        Object[] ordenInvalida = {
                "ORD001", "INVALIDO", "VERACRUZ",
                "CDMX", "2026-01-01", "2026-01-02"
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(ordenInvalida));

        assertThrows(IllegalArgumentException.class,
                () -> repository.findAll());
    }

    @Test
    void mapearOrdenes_ColumnasIncompletas() {

        Object[] ordenIncompleta = {
                "ORD001", "EN_TRANSITO"
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(ordenIncompleta));

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> repository.findAll());
    }

    @Test
    void mapearOrdenes_ResultadoNoEsArray() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDENES)).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList("ERROR"));

        assertThrows(ClassCastException.class,
                () -> repository.findAll());
    }
}

