package com.example.conductores.repository;

import java.util.List;
import org.mockito.Mock;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.never;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doReturn;
import jakarta.persistence.StoredProcedureQuery;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.conductores.dto.ConductoresDTO;
import org.junit.jupiter.api.extension.ExtendWith;
import com.example.conductores.values.GeneralValue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
public class ConductoresRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private StoredProcedureQuery query;

    @InjectMocks
    private ConductoresRepository conductoresRepository;

    private ConductoresDTO conductor;

    @BeforeEach
    void setUp() {
        conductor = new ConductoresDTO();
        conductor.setIdConductor("1");
        conductor.setNombre("Juan Perez");
        conductor.setLicencia("LIC123");
        conductor.setActivo("S");
    }

    @Test
    void testFindAll() {

        Object[] resultado = {
                1,
                "Juan Perez",
                "LIC123",
                "S"
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES))
                .thenReturn(query);

        when(query.execute()).thenReturn(true);

        when(query.getResultList())
                .thenReturn(Collections.singletonList(resultado));

        List<ConductoresDTO> resultadoConsulta =
                conductoresRepository.findAll();

        assertNotNull(resultadoConsulta);
        assertEquals(1, resultadoConsulta.size());

        ConductoresDTO dto = resultadoConsulta.get(0);

        assertEquals("1", dto.getIdConductor());
        assertEquals("Juan Perez", dto.getNombre());
        assertEquals("LIC123", dto.getLicencia());
        assertEquals("S", dto.getActivo());

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES);

        verify(query).registerStoredProcedureParameter(
                1, void.class, ParameterMode.REF_CURSOR);

        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void testFindAllSinResultados() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES))
                .thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.emptyList());

        List<ConductoresDTO> resultado =
                conductoresRepository.findAll();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void testFindByNombre() {

        String nombre = "Juan Perez";

        Object[] resultado = {
                1,
                "Juan Perez",
                "LIC123",
                "S"
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTOR))
                .thenReturn(query);

        when(query.execute()).thenReturn(true);

        when(query.getResultList())
                .thenReturn(Collections.singletonList(resultado));

        List<ConductoresDTO> resultadoConsulta =
                conductoresRepository.findByNombre(nombre);

        assertNotNull(resultadoConsulta);
        assertEquals(1, resultadoConsulta.size());

        ConductoresDTO dto = resultadoConsulta.get(0);

        assertEquals("1", dto.getIdConductor());
        assertEquals(nombre, dto.getNombre());
        assertEquals("LIC123", dto.getLicencia());
        assertEquals("S", dto.getActivo());

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTOR);

        verify(query).registerStoredProcedureParameter(
                1, void.class, ParameterMode.REF_CURSOR);

        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN);

        verify(query).setParameter(2, nombre);

        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void testFindByNombreSinResultados() {

        String nombre = "Nombre inexistente";

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTOR))
                .thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.emptyList());

        List<ConductoresDTO> resultado =
                conductoresRepository.findByNombre(nombre);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(query).setParameter(2, nombre);
        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void testFindByNombreErrorExecute() {

        String nombre = "Juan Perez";

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTOR))
                .thenReturn(query);

        when(query.execute())
                .thenThrow(new RuntimeException("Error al consultar conductor"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductoresRepository.findByNombre(nombre)
        );

        assertEquals(
                "Error al consultar conductor",
                exception.getMessage()
        );

        verify(query).setParameter(2, nombre);
        verify(query).execute();
        verify(query, never()).getResultList();
    }

    @Test
    void testSave() {

        doReturn(query).when(entityManager)
                .createStoredProcedureQuery(
                        GeneralValue.SP_SETCONDUCTOR);

        when(query.execute()).thenReturn(true);

        assertDoesNotThrow(() ->
                conductoresRepository.save(conductor));

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_SETCONDUCTOR);

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN);

        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN);

        verify(query).registerStoredProcedureParameter(
                3, String.class, ParameterMode.IN);

        verify(query).setParameter(1, "Juan Perez");
        verify(query).setParameter(2, "LIC123");
        verify(query).setParameter(3, "S");

        verify(query).execute();
    }

    @Test
    void testSaveErrorExecute() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_SETCONDUCTOR))
                .thenReturn(query);

        when(query.execute())
                .thenThrow(new RuntimeException("Error al guardar conductor"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductoresRepository.save(conductor)
        );

        assertEquals(
                "Error al guardar conductor",
                exception.getMessage()
        );

        verify(query).setParameter(1, "Juan Perez");
        verify(query).setParameter(2, "LIC123");
        verify(query).setParameter(3, "S");
        verify(query).execute();
    }

    @Test
    void testUpdate() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_UPDTCONDUCTOR))
                .thenReturn(query);

        when(query.execute()).thenReturn(true);

        assertDoesNotThrow(() ->
                conductoresRepository.update(conductor));

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_UPDTCONDUCTOR);

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN);

        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN);

        verify(query).setParameter(1, "S");
        verify(query).setParameter(2, "Juan Perez");

        verify(query).execute();
    }

    @Test
    void testUpdateErrorExecute() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_UPDTCONDUCTOR))
                .thenReturn(query);

        when(query.execute())
                .thenThrow(new RuntimeException("Error al actualizar conductor"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductoresRepository.update(conductor)
        );

        assertEquals(
                "Error al actualizar conductor",
                exception.getMessage()
        );

        verify(query).setParameter(1, "S");
        verify(query).setParameter(2, "Juan Perez");
        verify(query).execute();
    }

    @Test
    void testDelete() {

        String nombre = "Juan Perez";

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_DELCONDUCTOR))
                .thenReturn(query);

        when(query.execute()).thenReturn(true);

        assertDoesNotThrow(() ->
                conductoresRepository.delete(nombre));

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_DELCONDUCTOR);

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN);

        verify(query).setParameter(1, nombre);

        verify(query).execute();
    }

    @Test
    void testDeleteErrorExecute() {

        String nombre = "Juan Perez";

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_DELCONDUCTOR))
                .thenReturn(query);

        when(query.execute())
                .thenThrow(new RuntimeException("Error al eliminar conductor"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductoresRepository.delete(nombre)
        );

        assertEquals(
                "Error al eliminar conductor",
                exception.getMessage()
        );

        verify(query).setParameter(1, nombre);
        verify(query).execute();
    }

    @Test
    void testFindAllConValoresNull() {

        Object[] resultado = {
                null,
                null,
                null,
                null
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES))
                .thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.singletonList(resultado));

        List<ConductoresDTO> resultadoConsulta =
                conductoresRepository.findAll();

        assertNotNull(resultadoConsulta);
        assertEquals(1, resultadoConsulta.size());

        ConductoresDTO dto = resultadoConsulta.get(0);

        assertNull(dto.getIdConductor());
        assertNull(dto.getNombre());
        assertNull(dto.getLicencia());
        assertNull(dto.getActivo());
    }

    @Test
    void testFindAllErrorExecute() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES))
                .thenReturn(query);

        when(query.execute())
                .thenThrow(new RuntimeException("Error al ejecutar procedimiento"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductoresRepository.findAll()
        );

        assertEquals(
                "Error al ejecutar procedimiento",
                exception.getMessage()
        );

        verify(query).execute();
        verify(query, never()).getResultList();
    }

    @Test
    void testFindAllConTiposDeDatosDiferentes() {

        Object[] resultado = {
                100,
                "Carlos",
                123456,
                true
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES))
                .thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.singletonList(resultado));

        List<ConductoresDTO> resultadoConsulta =
                conductoresRepository.findAll();

        ConductoresDTO dto = resultadoConsulta.get(0);

        assertEquals("100", dto.getIdConductor());
        assertEquals("Carlos", dto.getNombre());
        assertEquals("123456", dto.getLicencia());
        assertEquals("true", dto.getActivo());
    }

    @Test
    void testFindAllErrorCrearProcedimiento() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES))
                .thenThrow(new RuntimeException("Error al crear procedimiento"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductoresRepository.findAll()
        );

        assertEquals(
                "Error al crear procedimiento",
                exception.getMessage()
        );

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES);

        verify(query, never()).execute();
    }

    @Test
    void testFindAllErrorGetResultList() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETCONDUCTORES))
                .thenReturn(query);

        when(query.getResultList())
                .thenThrow(new RuntimeException("Error al recuperar resultados"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> conductoresRepository.findAll()
        );

        assertEquals(
                "Error al recuperar resultados",
                exception.getMessage()
        );

        verify(query).execute();
        verify(query).getResultList();
    }
}
