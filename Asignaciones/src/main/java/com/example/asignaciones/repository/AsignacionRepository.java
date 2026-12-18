package com.example.asignaciones.repository;

import java.util.List;
import java.util.Objects;
import java.util.ArrayList;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import com.example.asignaciones.dto.Status;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Repository;
import com.example.asignaciones.dto.AsignacionDTO;
import com.example.asignaciones.values.GeneralValue;
import org.springframework.beans.factory.annotation.Autowired;

@Repository
public class AsignacionRepository {

    @Autowired
    EntityManager entityManager;

    public List<AsignacionDTO> findAll() {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETASIGNACIONES);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.execute();

        return mapearAsignaciones(query.getResultList());
    }

    public void save(AsignacionDTO dto) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_SETASIGNACION);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(3,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(4,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(5,
                String.class, ParameterMode.IN);

        query.setParameter(1, dto.getIdOrden());
        query.setParameter(2, dto.getConductor());
        query.setParameter(3, dto.getArchivo());
        query.setParameter(4, dto.getImagen());
        query.setParameter(5, dto.getStatus().name());

        query.execute();
    }

    public List<AsignacionDTO> findByIdOrden(String idOrden) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETORDEN);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, idOrden);

        query.execute();

        return mapearAsignaciones(query.getResultList());
    }

    private List<AsignacionDTO> mapearAsignaciones(List<?> resultados) {
        List<AsignacionDTO> conductores = new ArrayList<>();
        for (Object resultado : resultados) {
            Object[] columnas = (Object[]) resultado;
            AsignacionDTO dto = new AsignacionDTO();
            dto.setIdAsignacion(Integer.parseInt(Objects.toString(columnas[0], null)));
            dto.setIdOrden(Objects.toString(columnas[1], null));
            dto.setConductor(Objects.toString(columnas[2], null));
            dto.setArchivo(Objects.toString(columnas[3], null));
            dto.setImagen(Objects.toString(columnas[4], null));
            dto.setStatus(Status.valueOf(Objects.toString(columnas[5], null)));
            conductores.add(dto);
        }
        return conductores;
    }
}
