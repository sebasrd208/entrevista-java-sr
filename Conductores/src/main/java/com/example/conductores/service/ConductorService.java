package com.example.conductores.service;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.persistence.PersistenceException;
import com.example.conductores.dto.ConductoresDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.example.conductores.repository.ConductoresRepository;

@Slf4j
@Service
public class ConductorService {

    @Autowired
    ConductoresRepository repository;

    @Transactional(readOnly = true)
    public List<ConductoresDTO> mostrar() {
        log.debug("Consultando todos los conductores...");
        try{
            List<ConductoresDTO> conductores = repository.findAll();
            log.info("Consulta de conductores completada. Registros encontrados: {}",
                    conductores.size());
            return conductores;
        }catch (PersistenceException s){
            log.error("Error al consultar los conductores en la base de datos", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional(readOnly = true)
    public ConductoresDTO buscar(String nombre) {
        log.debug("Buscando conductor por nombre...");
        try {
            List<ConductoresDTO> conductores =
                    repository.findByNombre(nombre);

            log.info("Consulta de conductor completada");
            return conductores.get(0);
        }catch(PersistenceException s){
            log.error("Error al buscar conductor", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional
    public void guardar(ConductoresDTO dto) {
        log.info("Iniciando registro de conductor...");
        try {
            dto.setActivo(String.valueOf(true));
            repository.save(dto);

            log.info("Conductor registrado correctamente");
        }catch(PersistenceException s){
            log.error("Error al registrar conductor en la base de datos", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional
    public void actualizar(ConductoresDTO dto) {

        boolean activo;

        if ("1".equals(dto.getActivo())) {
            activo = true;

        } else if ("0".equals(dto.getActivo())) {
            activo = false;

        } else {
            log.warn("Se intentó actualizar un conductor con un estado inválido");
            throw new IllegalArgumentException(
                    "El estado del conductor debe ser 1 o 0"
            );
        }

        log.info("Iniciando actualización de conductor...");
        try {
            dto.setActivo(String.valueOf(activo));
            repository.update(dto);
            log.info("Conductor actualizado correctamente");
        }catch(PersistenceException s){
            log.error("Error al actualizar conductor en la base de datos", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }

    @Transactional
    public void eliminar(String nombre) {
        log.info("Iniciando eliminación de conductor...");
        try {
            repository.delete(nombre);
            log.info("Conductor eliminado correctamente");
        }catch(PersistenceException s){
            log.error("Error al eliminar conductor en la base de datos", s);
            throw new RuntimeException(s.getMessage(), s);
        }
    }
}
