package com.example.asignaciones.resilience;

import feign.FeignException;
import org.springframework.stereotype.Service;
import com.example.asignaciones.feign.ConductorFeign;
import com.example.asignaciones.models.ConductoresDTO;
import org.springframework.beans.factory.annotation.Autowired;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class ConductorResilience {

    @Autowired
    ConductorFeign conductorFeign;

    @CircuitBreaker(name = "conductorService", fallbackMethod = "fallbackBuscar")
    public ConductoresDTO buscar(String nombre){
        try{
            return conductorFeign.buscar(nombre);
        }catch (FeignException.NotFound s){
            return null;
        }
    }

    public ConductoresDTO fallbackBuscar(String nombre, Exception e) {
        throw new RuntimeException("El servicio de Conductores no esta disponible");
    }

    @CircuitBreaker(name = "conductorService", fallbackMethod = "fallbackActualizar")
    public void actualizar(ConductoresDTO conductor){
        try{
            conductorFeign.actualizar(conductor);
        }catch (FeignException.NotFound s){
            throw new RuntimeException("Error al actualizar");
        }
    }

    public void fallbackActualizar(ConductoresDTO conductor, Exception e) {
        throw new RuntimeException("El servicio de Conductores no esta disponible");
    }

}
