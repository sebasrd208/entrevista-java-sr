package com.example.asignaciones.repository;

import java.util.List;
import org.mockito.Mock;
import java.util.ArrayList;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import static org.mockito.Mockito.verify;
import com.example.asignaciones.dto.Status;
import jakarta.persistence.StoredProcedureQuery;
import com.example.asignaciones.dto.AsignacionDTO;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.asignaciones.values.GeneralValue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class AsignacionRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private StoredProcedureQuery query;

    @InjectMocks
    private AsignacionRepository repository;

    @Test
    void findAll_DebeRetornarAsignacionesMapeadas() {

        List<Object[]> resultados = new ArrayList<>();

        resultados.add(new Object[]{
                "1",
                "orden-1",
                "conductor-1",
                "archivo-1.pdf",
                "imagen-1.png",
                "ASIGNADO"
        });

        resultados.add(new Object[]{
                "2",
                "orden-2",
                "conductor-2",
                "archivo-2.pdf",
                "imagen-2.jpg",
                "ASIGNADO"
        });

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETASIGNACIONES
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(resultados);

        List<AsignacionDTO> resultado = repository.findAll();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        AsignacionDTO primera = resultado.get(0);

        assertEquals("1", primera.getIdAsignacion());
        assertEquals("orden-1", primera.getIdOrden());
        assertEquals("conductor-1", primera.getConductor());
        assertEquals("archivo-1.pdf", primera.getArchivo());
        assertEquals("imagen-1.png", primera.getImagen());
        assertEquals(Status.ASIGNADO, primera.getStatus());

        AsignacionDTO segunda = resultado.get(1);

        assertEquals("2", segunda.getIdAsignacion());
        assertEquals("orden-2", segunda.getIdOrden());
        assertEquals("conductor-2", segunda.getConductor());
        assertEquals("archivo-2.pdf", segunda.getArchivo());
        assertEquals("imagen-2.jpg", segunda.getImagen());
        assertEquals(Status.ASIGNADO, segunda.getStatus());

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_GETASIGNACIONES
        );

        verify(query).registerStoredProcedureParameter(
                1, void.class, ParameterMode.REF_CURSOR
        );

        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void findAll_SinResultados_DebeRetornarListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETASIGNACIONES
        )).thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.emptyList());

        List<AsignacionDTO> resultado = repository.findAll();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void save_DebeEjecutarProcedimientoConParametrosCorrectos() {

        AsignacionDTO dto = new AsignacionDTO();

        dto.setIdOrden("orden-1");
        dto.setConductor("conductor-1");
        dto.setArchivo("archivo.pdf");
        dto.setImagen("imagen.png");
        dto.setStatus(Status.ASIGNADO);

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_SETASIGNACION
        )).thenReturn(query);

        repository.save(dto);

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_SETASIGNACION
        );

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN
        );

        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN
        );

        verify(query).registerStoredProcedureParameter(
                3, String.class, ParameterMode.IN
        );

        verify(query).registerStoredProcedureParameter(
                4, String.class, ParameterMode.IN
        );

        verify(query).registerStoredProcedureParameter(
                5, String.class, ParameterMode.IN
        );

        verify(query).setParameter(1, "orden-1");
        verify(query).setParameter(2, "conductor-1");
        verify(query).setParameter(3, "archivo.pdf");
        verify(query).setParameter(4, "imagen.png");
        verify(query).setParameter(5, Status.ASIGNADO.name());

        verify(query).execute();
    }

    @Test
    void findByIdOrden_DebeRetornarAsignacionesMapeadas() {

        List<Object[]> resultados = new ArrayList<>();

        resultados.add(new Object[]{
                "1",
                "orden-1",
                "conductor-1",
                "archivo.pdf",
                "imagen.png",
                "ASIGNADO"
        });

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDEN
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(resultados);

        List<AsignacionDTO> resultado =
                repository.findByIdOrden("orden-1");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());

        AsignacionDTO asignacion = resultado.get(0);

        assertEquals("1", asignacion.getIdAsignacion());
        assertEquals("orden-1", asignacion.getIdOrden());
        assertEquals("conductor-1", asignacion.getConductor());
        assertEquals("archivo.pdf", asignacion.getArchivo());
        assertEquals("imagen.png", asignacion.getImagen());
        assertEquals(Status.ASIGNADO, asignacion.getStatus());

        verify(entityManager).createStoredProcedureQuery(
                GeneralValue.SP_GETORDEN
        );

        verify(query).registerStoredProcedureParameter(
                1, void.class, ParameterMode.REF_CURSOR
        );

        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN
        );

        verify(query).setParameter(2, "orden-1");

        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void findByIdOrden_SinResultados_DebeRetornarListaVacia() {

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETORDEN
        )).thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.emptyList());

        List<AsignacionDTO> resultado =
                repository.findByIdOrden("orden-1");

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(query).setParameter(2, "orden-1");
        verify(query).execute();
        verify(query).getResultList();
    }

    @Test
    void findAll_ColumnasNulas_DebeMapearValoresNulos() {

        List<Object[]> resultados = new ArrayList<>();

        resultados.add(new Object[]{
                null,
                null,
                null,
                null,
                null,
                "ASIGNADO"
        });

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETASIGNACIONES
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(resultados);

        List<AsignacionDTO> resultado = repository.findAll();

        assertEquals(1, resultado.size());

        AsignacionDTO asignacion = resultado.get(0);

        assertNull(asignacion.getIdAsignacion());
        assertNull(asignacion.getIdOrden());
        assertNull(asignacion.getConductor());
        assertNull(asignacion.getArchivo());
        assertNull(asignacion.getImagen());

        assertEquals(Status.ASIGNADO, asignacion.getStatus());
    }

    @Test
    void findAll_EstadoInvalido_DebeLanzarExcepcion() {

        List<Object[]> resultados = new ArrayList<>();

        resultados.add(new Object[]{
                "1",
                "orden-1",
                "conductor-1",
                "archivo.pdf",
                "imagen.png",
                "ESTADO_INVALIDO"
        });

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETASIGNACIONES
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(resultados);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.findAll()
        );

        verify(query).execute();
        verify(query).getResultList();
    }
}
