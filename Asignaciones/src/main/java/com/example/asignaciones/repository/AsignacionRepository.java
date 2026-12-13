package com.example.asignaciones.repository;

import com.example.asignaciones.entity.Asignacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AsignacionRepository extends JpaRepository<Asignacion, Integer> {

    public Optional<Asignacion> findByIdOrden(String idOrden);
}
