package com.example.asignaciones.service;

import java.net.URI;
import java.util.Map;
import java.util.List;
import org.mockito.Mock;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.any;
import org.junit.jupiter.api.AfterEach;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import com.example.asignaciones.dto.Status;
import com.example.asignaciones.models.Estado;
import com.example.asignaciones.models.OrdenDTO;
import com.example.asignaciones.dto.AsignacionDTO;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.mock.web.MockMultipartFile;
import com.example.asignaciones.models.ConductoresDTO;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import com.example.asignaciones.resilience.OrdenResilience;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import com.example.asignaciones.resilience.ConductorResilience;
import com.example.asignaciones.repository.AsignacionRepository;

@ExtendWith(MockitoExtension.class)
public class AsignacionServiceTest {

    @Mock
    private AsignacionRepository repository;

    @Mock
    private ConductorResilience conductorResilience;

    @Mock
    private OrdenResilience ordenResilience;

    @InjectMocks
    private AsignacionService service;

    @TempDir
    Path tempDir;

    private String homeOriginal;
    private OrdenDTO orden;
    private ConductoresDTO conductor;

    private MockMultipartFile pdf;
    private MockMultipartFile imagen;

    @BeforeEach
    void setUp() {
        homeOriginal = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());

        orden = new OrdenDTO();
        orden.setEstado(Estado.CREADO);

        conductor = new ConductoresDTO();
        conductor.setActivo("true");

        pdf = new MockMultipartFile(
                "archivo",
                "documento.pdf",
                "application/pdf",
                "contenido pdf".getBytes()
        );

        imagen = new MockMultipartFile(
                "imagen",
                "conductor.png",
                "image/png",
                "contenido imagen".getBytes()
        );
    }

    @AfterEach
    void restoreHome() {
        if (homeOriginal != null) {
            System.setProperty("user.home", homeOriginal);
        } else {
            System.clearProperty("user.home");
        }
    }

    @Test
    void listar_DebeRetornarAsignaciones() {
        List<AsignacionDTO> asignaciones = List.of(
                new AsignacionDTO(),
                new AsignacionDTO()
        );

        when(repository.findAll()).thenReturn(asignaciones);

        List<AsignacionDTO> resultado = service.listar();

        assertEquals(2, resultado.size());
        assertSame(asignaciones, resultado);

        verify(repository).findAll();
    }

    @Test
    void listar_DebeRetornarListaVacia() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<AsignacionDTO> resultado = service.listar();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository).findAll();
    }

    @Test
    void asignar_PdfNulo_DebeLanzarExcepcion() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", null, imagen
                )
        );

        assertEquals("El PDF es obligatorio", exception.getMessage());

        verifyNoInteractions(
                ordenResilience,
                conductorResilience,
                repository
        );
    }

    @Test
    void asignar_PdfVacio_DebeLanzarExcepcion() {
        MockMultipartFile archivoVacio = new MockMultipartFile(
                "archivo",
                "documento.pdf",
                "application/pdf",
                new byte[0]
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", archivoVacio, imagen
                )
        );

        assertEquals("El PDF es obligatorio", exception.getMessage());

        verifyNoInteractions(
                ordenResilience,
                conductorResilience,
                repository
        );
    }

    @Test
    void asignar_PdfFormatoIncorrecto_DebeLanzarExcepcion() {
        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "documento.txt",
                "text/plain",
                "contenido".getBytes()
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", archivo, imagen
                )
        );

        assertEquals(
                "Solo se permiten archivos PDF",
                exception.getMessage()
        );

        verifyNoInteractions(
                ordenResilience,
                conductorResilience,
                repository
        );
    }

    @Test
    void asignar_ImagenNula_DebeLanzarExcepcion() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, null
                )
        );

        assertEquals("La imagen es obligatoria", exception.getMessage());

        verifyNoInteractions(
                ordenResilience,
                conductorResilience,
                repository
        );
    }

    @Test
    void asignar_ImagenVacia_DebeLanzarExcepcion() {
        MockMultipartFile imagenVacia = new MockMultipartFile(
                "imagen",
                "imagen.png",
                "image/png",
                new byte[0]
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagenVacia
                )
        );

        assertEquals("La imagen es obligatoria", exception.getMessage());

        verifyNoInteractions(
                ordenResilience,
                conductorResilience,
                repository
        );
    }

    @Test
    void asignar_ImagenFormatoIncorrecto_DebeLanzarExcepcion() {
        MockMultipartFile imagenIncorrecta = new MockMultipartFile(
                "imagen",
                "imagen.gif",
                "image/gif",
                "contenido".getBytes()
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagenIncorrecta
                )
        );

        assertEquals(
                "Solo se permiten imágenes con formato PNG o JPG",
                exception.getMessage()
        );

        verifyNoInteractions(
                ordenResilience,
                conductorResilience,
                repository
        );
    }

    @Test
    void asignar_NombreImagenInvalido_DebeLanzarExcepcion() {
        MockMultipartFile imagenInvalida = new MockMultipartFile(
                "imagen",
                "imagen.gif",
                "image/png",
                "contenido".getBytes()
        );

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagenInvalida
                )
        );

        assertEquals(
                "La imagen debe ser PNG o JPG",
                exception.getMessage()
        );

        verify(ordenResilience).buscar("orden-1");
        verify(conductorResilience).buscar("conductor-1");

        verify(repository, never()).save(any(AsignacionDTO.class));
        verify(ordenResilience, never()).actualizar(any());
        verify(conductorResilience, never()).actualizar(any());
    }

    @Test
    void asignar_OrdenInexistente_DebeLanzarExcepcion() {
        when(ordenResilience.buscar("orden-1")).thenReturn(null);

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagen
                )
        );

        assertEquals("La orden no existe", exception.getMessage());

        verify(ordenResilience).buscar("orden-1");
        verifyNoInteractions(conductorResilience);

        verify(repository, never()).save(any(AsignacionDTO.class));
    }

    @Test
    void asignar_OrdenNoCreada_DebeLanzarExcepcion() {
        orden.setEstado(Estado.EN_TRANSITO);

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagen
                )
        );

        assertEquals(
                "Esta orden ya esta asignada",
                exception.getMessage()
        );

        verify(ordenResilience).buscar("orden-1");
        verifyNoInteractions(conductorResilience);

        verify(repository, never()).save(any(AsignacionDTO.class));
    }

    @Test
    void asignar_ConductorInexistente_DebeLanzarExcepcion() {
        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1")).thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagen
                )
        );

        assertEquals(
                "El conductor no está disponible",
                exception.getMessage()
        );

        verify(repository, never()).save(any(AsignacionDTO.class));
        verify(ordenResilience, never()).actualizar(any());
        verify(conductorResilience, never()).actualizar(any());
    }

    @Test
    void asignar_ConductorInactivo_DebeLanzarExcepcion() {
        conductor.setActivo("false");

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagen
                )
        );

        assertEquals(
                "El conductor no está disponible",
                exception.getMessage()
        );

        verify(repository, never()).save(any(AsignacionDTO.class));
        verify(ordenResilience, never()).actualizar(any());
        verify(conductorResilience, never()).actualizar(any());
    }

    @Test
    void asignar_DatosCorrectos_DebeGuardarAsignacionYActualizarDatos()
            throws IOException {

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        AsignacionDTO resultado = service.asignar(
                "orden-1", "conductor-1", pdf, imagen
        );

        assertNotNull(resultado);

        assertEquals("orden-1", resultado.getIdOrden());
        assertEquals("conductor-1", resultado.getConductor());
        assertEquals(Status.ASIGNADO, resultado.getStatus());

        assertTrue(resultado.getArchivo().endsWith(".pdf"));
        assertTrue(resultado.getImagen().endsWith(".png"));

        assertTrue(Files.exists(
                Paths.get(URI.create(resultado.getArchivo()))
        ));

        assertTrue(Files.exists(
                Paths.get(URI.create(resultado.getImagen()))
        ));

        assertEquals(Estado.EN_TRANSITO, orden.getEstado());
        assertEquals("0", conductor.getActivo());

        verify(repository).save(any(AsignacionDTO.class));

        verify(ordenResilience).actualizar(orden);
        verify(conductorResilience).actualizar(conductor);
    }

    @Test
    void asignar_ImagenJpg_DebeGuardarExtensionCorrecta()
            throws IOException {

        MockMultipartFile imagenJpg = new MockMultipartFile(
                "imagen",
                "conductor.JPG",
                "image/jpeg",
                "contenido".getBytes()
        );

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        AsignacionDTO resultado = service.asignar(
                "orden-1", "conductor-1", pdf, imagenJpg
        );

        assertTrue(resultado.getImagen().endsWith(".jpg"));

        assertTrue(Files.exists(
                Paths.get(URI.create(resultado.getImagen()))
        ));

        verify(repository).save(any(AsignacionDTO.class));
        verify(ordenResilience).actualizar(orden);
        verify(conductorResilience).actualizar(conductor);
    }

    @Test
    void asignar_ErrorAlActualizarOrden_DebePropagarExcepcion() {
        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        doThrow(new RuntimeException("Error al actualizar orden"))
                .when(ordenResilience).actualizar(orden);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagen
                )
        );

        assertEquals(
                "Error al actualizar orden",
                exception.getMessage()
        );

        verify(repository).save(any(AsignacionDTO.class));
        verify(ordenResilience).actualizar(orden);

        verify(conductorResilience, never()).actualizar(any());
    }

    @Test
    void asignar_ErrorAlActualizarConductor_DebePropagarExcepcion() {
        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        doThrow(new RuntimeException("Error al actualizar conductor"))
                .when(conductorResilience).actualizar(conductor);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.asignar(
                        "orden-1", "conductor-1", pdf, imagen
                )
        );

        assertEquals(
                "Error al actualizar conductor",
                exception.getMessage()
        );

        assertEquals(Estado.EN_TRANSITO, orden.getEstado());
        assertEquals("0", conductor.getActivo());

        verify(repository).save(any(AsignacionDTO.class));
        verify(ordenResilience).actualizar(orden);
        verify(conductorResilience).actualizar(conductor);
    }

    @Test
    void obtenerRelacion_AsignacionInexistente_DebeRetornarError() {
        when(repository.findByIdOrden("orden-1"))
                .thenReturn(Collections.emptyList());

        Map<String, Object> resultado =
                service.obtenerRelacion("orden-1");

        assertTrue(resultado.containsKey("error"));

        assertEquals(
                "No existe una asignación para esta orden",
                resultado.get("error")
        );

        verify(repository).findByIdOrden("orden-1");
        verifyNoInteractions(ordenResilience, conductorResilience);
    }

    @Test
    void obtenerRelacion_RepositorioRetornaNull_DebeRetornarError() {
        when(repository.findByIdOrden("orden-1")).thenReturn(null);

        Map<String, Object> resultado =
                service.obtenerRelacion("orden-1");

        assertEquals(
                "No existe una asignación para esta orden",
                resultado.get("error")
        );

        verifyNoInteractions(ordenResilience, conductorResilience);
    }

    @Test
    void obtenerRelacion_OrdenInexistente_DebeRetornarMensaje() {
        AsignacionDTO asignacion = new AsignacionDTO();
        asignacion.setIdOrden("orden-1");
        asignacion.setConductor("conductor-1");

        when(repository.findByIdOrden("orden-1"))
                .thenReturn(List.of(asignacion));

        when(ordenResilience.buscar("orden-1")).thenReturn(null);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        Map<String, Object> resultado =
                service.obtenerRelacion("orden-1");

        assertSame(asignacion, resultado.get("Asignación"));

        assertEquals(
                "No se encontró la orden",
                resultado.get("Orden")
        );

        assertSame(conductor, resultado.get("Conductor"));

        verify(ordenResilience).buscar("orden-1");
        verify(conductorResilience).buscar("conductor-1");
    }

    @Test
    void obtenerRelacion_ConductorInexistente_DebeRetornarMensaje() {
        AsignacionDTO asignacion = new AsignacionDTO();
        asignacion.setIdOrden("orden-1");
        asignacion.setConductor("conductor-1");

        when(repository.findByIdOrden("orden-1"))
                .thenReturn(List.of(asignacion));

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1")).thenReturn(null);

        Map<String, Object> resultado =
                service.obtenerRelacion("orden-1");

        assertSame(asignacion, resultado.get("Asignación"));
        assertSame(orden, resultado.get("Orden"));

        assertEquals(
                "No se encontró el conductor",
                resultado.get("Conductor")
        );

        verify(ordenResilience).buscar("orden-1");
        verify(conductorResilience).buscar("conductor-1");
    }

    @Test
    void asignar_NombreImagenNulo_DebeLanzarExcepcion() {

        MockMultipartFile imagenSinNombre = new MockMultipartFile(
                "imagen",
                null,
                "image/png",
                "contenido".getBytes()
        );

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);

        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.asignar(
                        "orden-1",
                        "conductor-1",
                        pdf,
                        imagenSinNombre
                )
        );

        assertEquals(
                "La imagen debe ser PNG o JPG",
                exception.getMessage()
        );

        verify(ordenResilience).buscar("orden-1");
        verify(conductorResilience).buscar("conductor-1");

        verify(repository, never()).save(any(AsignacionDTO.class));
        verify(ordenResilience, never()).actualizar(any());
        verify(conductorResilience, never()).actualizar(any());
    }

    @Test
    void obtenerRelacion_DatosCorrectos_DebeRetornarTodaLaInformacion() {
        AsignacionDTO asignacion = new AsignacionDTO();
        asignacion.setIdOrden("orden-1");
        asignacion.setConductor("conductor-1");

        when(repository.findByIdOrden("orden-1"))
                .thenReturn(List.of(asignacion));

        when(ordenResilience.buscar("orden-1")).thenReturn(orden);
        when(conductorResilience.buscar("conductor-1"))
                .thenReturn(conductor);

        Map<String, Object> resultado =
                service.obtenerRelacion("orden-1");

        assertEquals(3, resultado.size());

        assertSame(asignacion, resultado.get("Asignación"));
        assertSame(orden, resultado.get("Orden"));
        assertSame(conductor, resultado.get("Conductor"));

        verify(repository).findByIdOrden("orden-1");
        verify(ordenResilience).buscar("orden-1");
        verify(conductorResilience).buscar("conductor-1");
    }
}