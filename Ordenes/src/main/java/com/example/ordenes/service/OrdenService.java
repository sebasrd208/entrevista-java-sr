package com.example.ordenes.service;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import com.example.ordenes.dto.Estado;
import com.example.ordenes.dto.OrdenDTO;
import org.springframework.stereotype.Service;
import jakarta.persistence.PersistenceException;
import com.example.ordenes.repository.OrdenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class OrdenService {

    @Autowired
    OrdenRepository repository;

    @Transactional(readOnly = true)
    public List<OrdenDTO> mostrar() {
        log.debug("Consultando todas las ordenes...");
        try {
            List<OrdenDTO> ordenes = repository.findAll();
            log.info("Consulta de ordenes completada. Registros encontrados: {}",
                    ordenes.size());
            return repository.findAll();
        }catch (PersistenceException s){
            log.error("Error al consultar los conductores", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscar(String idOrden) {
        log.debug("Buscando orden por id...");
        try {
            List<OrdenDTO> ordenes =
                    repository.findById(idOrden);
            log.info("Consulta de conductor completada");
            return ordenes.get(0);
        }catch(PersistenceException s){
            log.error("Error al buscar orden", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarEstado(Estado estado) {
        log.debug("Filtrando por estado...");
        try {
            List<OrdenDTO> ordenes =
                    repository.findByEstado(estado);
            log.info("Filtrado exitoso");
            return ordenes.get(0);

        }catch(PersistenceException s){
            log.error("Error al filtrar datos por estado");
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarOrigen(String origen) {
        log.debug("Filtrando por origen...");
        try {
            List<OrdenDTO> ordenes =
                    repository.findByOrigen(origen);

            log.info("Filtrado exitoso: "+ordenes+" orígenes");
            return ordenes.get(0);

        }catch(PersistenceException s){
            log.error("Error al filtrar datos por origen");
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarDestino(String destino) {
        log.debug("Filtrando por destino...");
        try {
            List<OrdenDTO> ordenes =
                    repository.findByDestino(destino);

            log.info("Filtrado exitoso: "+ordenes+" destinos");
            return ordenes.get(0);

        }catch(PersistenceException s){
            log.error("Error al filtrar datos por destino");
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarActualizado(String actualizado) {
        log.debug("Filtrando por actualización...");
        try {
            List<OrdenDTO> ordenes =
                    repository.findByActualizado(actualizado);
            log.info("Filtrado exitoso: "+ordenes+" actualizados");
            return ordenes.get(0);

        }catch(PersistenceException s){
            log.error("Error al filtrar datos por actualización");
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarCreado(String creado) {
        log.debug("Filtrando por creación...");
        try {
            List<OrdenDTO> ordenes =
                    repository.findByCreado(creado);
            log.info("Filtrado exitoso: "+ordenes+" creados");

            return ordenes.get(0);
        }catch(PersistenceException s){
            log.error("Error al filtrar datos por creación");
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional
    public void guardar(OrdenDTO dto) {
        log.info("Iniciando registro de orden...");
        try {
            log.info("Orden registrada correctamente");
            dto.setEstado(Estado.CREADO);
            repository.save(dto);
        }catch(PersistenceException s){
            log.error("Error al registrar orden", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional
    public void actualizar(OrdenDTO dto) {
        log.info("Iniciando actualización de orden...");
        try {
            log.info("Orden actualizada correctamente");
            repository.update(dto);
        }catch(PersistenceException s){
            log.error("Error al actualizar orden", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional
    public void eliminar(String idOrden) {
        log.info("Iniciando eliminación de orden...");
        try {
            log.info("Orden eliminado correctamente");
            repository.delete(idOrden);
        }catch(PersistenceException s){
            log.error("Error al eliminar orden", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }
}
