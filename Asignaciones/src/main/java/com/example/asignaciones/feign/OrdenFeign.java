package com.example.asignaciones.feign;

import com.example.asignaciones.models.OrdenDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name="Ordenes", url="http://localhost:8091", path="/ordenes")
public interface OrdenFeign {

    @GetMapping("/buscar")
    public OrdenDTO buscar(@RequestParam String idOrden);

    @PutMapping("/actualizar")
    public void actualizar(OrdenDTO dto);
}
