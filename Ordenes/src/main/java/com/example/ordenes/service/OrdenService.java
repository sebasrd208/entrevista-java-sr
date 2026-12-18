package com.example.ordenes.service;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import com.example.ordenes.dto.Estado;
import com.example.ordenes.dto.OrdenDTO;
import org.springframework.stereotype.Service;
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
        List<OrdenDTO> ordenes = repository.findAll();
        log.info("Consulta de ordenes completada. Registros encontrados: {}",
                ordenes.size());
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscar(String idOrden) {
        log.debug("Buscando orden por id...");

        List<OrdenDTO> ordenes =
                repository.findById(idOrden);
        log.info("Consulta de conductor completada");
        return ordenes.get(0);
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarEstado(Estado estado) {
        log.debug("Filtrando por estado...");
        List<OrdenDTO> ordenes =
                repository.findByEstado(estado);
        log.info("Filtrado exitoso");
        return ordenes.get(0);
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarOrigen(String origen) {
        log.debug("Filtrando por origen...");

        List<OrdenDTO> ordenes =
                repository.findByOrigen(origen);

        log.info("Filtrado exitoso: {} orígenes", ordenes);
        return ordenes.get(0);
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarDestino(String destino) {
        log.debug("Filtrando por destino...");
        List<OrdenDTO> ordenes =
                repository.findByDestino(destino);

        log.info("Filtrado exitoso: {} destinos", ordenes);
        return ordenes.get(0);
    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarActualizado(String actualizado) {
        log.debug("Filtrando por actualización...");
        List<OrdenDTO> ordenes =
                repository.findByActualizado(actualizado);
        log.info("Filtrado exitoso: {} actualizados", ordenes);
        return ordenes.get(0);

    }

    @Transactional(readOnly = true)
    public OrdenDTO buscarCreado(String creado) {
        log.debug("Filtrando por creación...");
        List<OrdenDTO> ordenes =
                repository.findByCreado(creado);
        log.info("Filtrado exitoso: {} creados", ordenes);

        return ordenes.get(0);
    }

    @Transactional
    public void guardar(OrdenDTO dto) {
        log.info("Iniciando registro de orden...");
        dto.setEstado(Estado.CREADO);
        repository.save(dto);
        log.info("Orden registrada correctamente");
    }

    @Transactional
    public void actualizar(OrdenDTO dto) {
        log.info("Iniciando actualización de orden...");
        repository.update(dto);
        log.info("Orden actualizada correctamente");
    }

    @Transactional
    public void eliminar(String idOrden) {
        log.info("Iniciando eliminación de orden...");
        repository.delete(idOrden);
        log.info("Orden eliminado correctamente");
    }
}
