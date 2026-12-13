package com.example.asignaciones.service;

import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.HashMap;
import java.nio.file.Path;
import java.io.IOException;
import java.nio.file.Paths;
import java.nio.file.Files;
import lombok.extern.slf4j.Slf4j;
import jakarta.transaction.Transactional;
import com.example.asignaciones.models.Estado;
import com.example.asignaciones.entity.Status;
import org.springframework.stereotype.Service;
import com.example.asignaciones.models.OrdenDTO;
import com.example.asignaciones.entity.Asignacion;
import jakarta.persistence.EntityNotFoundException;
import com.example.asignaciones.models.ConductoresDTO;
import org.springframework.web.multipart.MultipartFile;
import com.example.asignaciones.resilience.OrdenResilience;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.asignaciones.resilience.ConductorResilience;
import com.example.asignaciones.repository.AsignacionRepository;

@Slf4j
@Service
public class AsignacionService {

    @Autowired
    AsignacionRepository repository;

    @Autowired
    ConductorResilience conductorResilience;

    @Autowired
    OrdenResilience ordenResilience;

    public List<Asignacion> listar(){
        log.info("Listando asignaciones...");
        return repository.findAll();
    }

    @Transactional
    public Asignacion asignar(String idOrden, String idConductor, MultipartFile archivo, MultipartFile imagen) throws IOException {
        log.info("Asignando conductor...");
        validarArchivos(archivo, imagen);
        OrdenDTO orden = ordenResilience.buscar(idOrden);

        if (orden == null) {
            log.error("Orden no disponible");
            throw new EntityNotFoundException("La orden no existe");
        }

        if (orden.getEstado() != Estado.CREADO) {
            log.error("Orden asignada");
            throw new IllegalArgumentException(
                    "Esta orden ya esta asignada");
        }

        ConductoresDTO conductor = conductorResilience.buscar(idConductor);

        if (conductor == null || "false".equals(conductor.getActivo())) {
            log.error("Conductor no disponible");
            throw new IllegalArgumentException(
                    "El conductor no está disponible");
        }

        Path folderPath = Paths.get(System.getProperty("user.home"), "asignaciones-data", "archivos");

        Files.createDirectories(folderPath);

        String nombreArchivo = UUID.randomUUID() + ".pdf";
        Path rutaArchivo = folderPath.resolve(nombreArchivo);
        Files.copy(archivo.getInputStream(), rutaArchivo);

        String nombreImagen = UUID.randomUUID()
                + obtenerExtension(imagen.getOriginalFilename());

        Path rutaImagen = folderPath.resolve(nombreImagen);
        Files.copy(imagen.getInputStream(), rutaImagen);

        Asignacion asignacion = new Asignacion();
        asignacion.setIdOrden(idOrden);
        asignacion.setIdConductor(idConductor);
        asignacion.setArchivo(rutaArchivo.toUri().toString());
        asignacion.setImagen(rutaImagen.toUri().toString());
        asignacion.setEstado(Status.ASIGNADO);

        Asignacion resultado = repository.save(asignacion);

        conductor.setActivo("0");
        conductorResilience.actualizar(conductor);

        return resultado;
    }

    public Map<String, Object> obtenerRelacion(String idOrden) {
        log.info("Obteniendo relaciones...");
        Map<String, Object> relacion = new HashMap<>();

        Asignacion asignacion = repository
                .findByIdOrden(idOrden)
                .orElse(null);

        if (asignacion == null) {
            log.error("Esta orden no tiene asignación");
            relacion.put("error",
                    "No existe una asignación para esta orden");
            return relacion;
        }

        relacion.put("Asignación", asignacion);

        OrdenDTO orden = ordenResilience.buscar(idOrden);

        if (orden == null) {
            log.error("Orden no localizada");
            relacion.put("Orden", "No se encontró la orden");
        } else {
            relacion.put("Orden", orden);
        }

        ConductoresDTO conductor =
                conductorResilience.buscar(asignacion.getIdConductor());

        if (conductor == null) {
            log.error("Conductor no localizado");
            relacion.put("Conductor", "No se encontró el conductor");
        } else {
            relacion.put("Conductor", conductor);
        }

        return relacion;
    }

    private void validarArchivos(MultipartFile archivo, MultipartFile imagen) {
        log.info("Validando archivos");
        if (archivo == null || archivo.isEmpty()) {
            log.warn("El PDF es obligatorio");
            throw new IllegalArgumentException("El PDF es obligatorio");
        }

        if (!"application/pdf".equals(archivo.getContentType())) {
            log.warn("Solo se permiten archivos PDF");
            throw new IllegalArgumentException("Solo se permiten archivos PDF");
        }

        if (imagen == null || imagen.isEmpty()) {
            log.warn("La imagen es obligatoria");
            throw new IllegalArgumentException("La imagen es obligatoria");
        }

        String tipo = imagen.getContentType();

        if (!"image/png".equals(tipo)
                && !"image/jpeg".equals(tipo)) {
            log.warn("Solo se permiten imágenes con formato PNG o JPG");
            throw new IllegalArgumentException("Solo se permiten imágenes con formato PNG o JPG");
        }
    }

    private String obtenerExtension(String nombre) {
        if (nombre == null || !nombre.matches("(?i)^.+\\.(png|jpg|jpeg)$")) {
            log.error("Solo se permiten imágenes con formato PNG o JPG");
            throw new IllegalArgumentException("La imagen debe ser PNG o JPG");
        }

        return nombre.substring(nombre.lastIndexOf(".")).toLowerCase();
    }
}
