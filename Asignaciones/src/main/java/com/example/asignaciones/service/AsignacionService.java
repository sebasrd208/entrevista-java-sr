package com.example.asignaciones.service;

import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;

import com.example.asignaciones.dto.Status;
import lombok.extern.slf4j.Slf4j;
import jakarta.transaction.Transactional;
import com.example.asignaciones.models.Estado;
import org.springframework.stereotype.Service;
import com.example.asignaciones.models.OrdenDTO;
import com.example.asignaciones.dto.AsignacionDTO;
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

    public List<AsignacionDTO> listar(){
        log.info("Listando asignaciones...");
        return repository.findAll();
    }

    @Transactional
    public AsignacionDTO asignar(String idOrden, String nombre, MultipartFile archivo, MultipartFile imagen) throws IOException {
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

        ConductoresDTO conductor = conductorResilience.buscar(nombre);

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

        AsignacionDTO asignacion = new AsignacionDTO();
        asignacion.setIdOrden(idOrden);
        asignacion.setConductor(nombre);
        asignacion.setArchivo(rutaArchivo.toUri().toString());
        asignacion.setImagen(rutaImagen.toUri().toString());
        asignacion.setStatus(Status.ASIGNADO);

        repository.save(asignacion);

        orden.setEstado(Estado.EN_TRANSITO);
        ordenResilience.actualizar(orden);

        conductor.setActivo("0");
        conductorResilience.actualizar(conductor);

        return asignacion;
    }

    public Map<String, Object> obtenerRelacion(String idOrden) {

        log.info("Obteniendo relaciones...");

        Map<String, Object> relacion = new HashMap<>();

        List<AsignacionDTO> asignaciones =
                repository.findByIdOrden(idOrden);

        if (asignaciones == null || asignaciones.isEmpty()) {
            log.error("Esta orden no tiene asignación");

            relacion.put("error",
                    "No existe una asignación para esta orden");

            return relacion;
        }

        for (AsignacionDTO asignacion: asignaciones){
            relacion.put("Asignación", asignacion);
            OrdenDTO orden = ordenResilience.buscar(idOrden);

            if (orden == null) {
                log.error("Orden no localizada");
                relacion.put("Orden", "No se encontró la orden");
            } else {
                relacion.put("Orden", orden);
            }

            ConductoresDTO conductor =
                    conductorResilience.buscar(asignacion.getConductor());

            if (conductor == null) {
                log.error("Conductor no localizado");
                relacion.put("Conductor", "No se encontró el conductor");
            } else {
                relacion.put("Conductor", conductor);
            }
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
