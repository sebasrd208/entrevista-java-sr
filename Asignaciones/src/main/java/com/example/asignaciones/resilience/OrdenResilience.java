package com.example.asignaciones.resilience;

import com.example.asignaciones.feign.OrdenFeign;
import com.example.asignaciones.models.OrdenDTO;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrdenResilience {

    @Autowired
    OrdenFeign ordenFeign;

    @CircuitBreaker(name = "ordenService", fallbackMethod = "fallbackBuscar")
    public OrdenDTO buscar(String idOrden){
        try{
            return ordenFeign.buscar(idOrden);
        }catch (FeignException.NotFound s){
            return null;
        }
    }

    public OrdenDTO fallbackBuscar(String idOrden, Exception e) {
        throw new RuntimeException("El servicio de Ordenes no esta disponible");
    }
}
