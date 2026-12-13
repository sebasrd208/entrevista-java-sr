package com.example.asignaciones.service;

import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.HashMap;
import java.nio.file.Path;
import java.io.IOException;
import java.nio.file.Paths;
import java.nio.file.Files;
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

@Service
public class AsignacionService {

    @Autowired
    AsignacionRepository repository;

    @Autowired
    ConductorResilience conductorResilience;

    @Autowired
    OrdenResilience ordenResilience;

    public List<Asignacion> listar(){
        return repository.findAll();
    }

    @Transactional
    public Asignacion asignar(String idOrden, String idConductor, MultipartFile archivo, MultipartFile imagen) throws IOException {

        validarArchivos(archivo, imagen);
        OrdenDTO orden = ordenResilience.buscar(idOrden);

        if (orden == null) {
            throw new EntityNotFoundException("La orden no existe");
        }

        if (orden.getEstado() != Estado.CREADO) {
            throw new IllegalArgumentException(
                    "La orden no está disponible para asignación");
        }

        ConductoresDTO conductor = conductorResilience.buscar(idConductor);

        if (conductor == null || "false".equals(conductor.getActivo())) {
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

        Map<String, Object> relacion = new HashMap<>();

        // Buscar asignación en H2
        Asignacion asignacion = repository
                .findByIdOrden(idOrden)
                .orElse(null);

        if (asignacion == null) {
            relacion.put("error",
                    "No existe una asignación para la orden " + idOrden);
            return relacion;
        }

        relacion.put("Asignación", asignacion);

        OrdenDTO orden = ordenResilience.buscar(idOrden);

        if (orden == null) {
            relacion.put("Orden", "No se encontró la orden");
        } else {
            relacion.put("Orden", orden);
        }

        ConductoresDTO conductor =
                conductorResilience.buscar(asignacion.getIdConductor());

        if (conductor == null) {
            relacion.put("Conductor", "No se encontró el conductor");
        } else {
            relacion.put("Conductor", conductor);
        }

        return relacion;
    }

    private void validarArchivos(MultipartFile archivo, MultipartFile imagen) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("El PDF es obligatorio");
        }

        if (!"application/pdf".equals(archivo.getContentType())) {
            throw new IllegalArgumentException("El archivo debe ser PDF");
        }

        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("La imagen es obligatoria");
        }

        String tipo = imagen.getContentType();

        if (!"image/png".equals(tipo)
                && !"image/jpeg".equals(tipo)) {
            throw new IllegalArgumentException(
                    "La imagen debe ser PNG o JPG");
        }
    }

    private String obtenerExtension(String nombre) {
        if (nombre == null || !nombre.matches("(?i)^.+\\.(png|jpg|jpeg)$")) {
            throw new IllegalArgumentException("La imagen debe ser PNG o JPG");
        }

        return nombre.substring(nombre.lastIndexOf(".")).toLowerCase();
    }
}
