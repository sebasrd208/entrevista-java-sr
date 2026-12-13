package com.example.asignaciones.feign;

import com.example.asignaciones.models.ConductoresDTO;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="Conductores", url="http://localhost:8092", path="/conductores")
public interface ConductorFeign {

    @GetMapping("/{nombre}")
    public ConductoresDTO buscar(@PathVariable String nombre);

    @PutMapping("/actualizar")
    public void actualizar(@Valid @RequestBody ConductoresDTO dto);

}
