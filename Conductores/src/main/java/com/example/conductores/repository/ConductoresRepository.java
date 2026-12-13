package com.example.conductores.repository;

import java.util.List;
import java.util.Objects;
import java.util.ArrayList;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Repository;
import com.example.conductores.dto.ConductoresDTO;
import com.example.conductores.values.GeneralValue;
import org.springframework.beans.factory.annotation.Autowired;

@Repository
public class ConductoresRepository {

    @Autowired
    EntityManager entityManager;

    public List<ConductoresDTO> findAll() {
        StoredProcedureQuery query = entityManager
                        .createStoredProcedureQuery(GeneralValue.SP_GETCONDUCTORES);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.execute();

        return mapearConductores(query.getResultList());
    }

    public List<ConductoresDTO> findByNombre(String nombre) {
        StoredProcedureQuery query = entityManager
                        .createStoredProcedureQuery(GeneralValue.SP_GETCONDUCTOR);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, nombre);

        query.execute();

        return mapearConductores(query.getResultList());
    }

    public void save(ConductoresDTO dto) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_SETCONDUCTOR);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(3,
                String.class, ParameterMode.IN);

        query.setParameter(1, dto.getNombre());
        query.setParameter(2, dto.getLicencia());
        query.setParameter(3, dto.getActivo());

        query.execute();
    }

    public void update(ConductoresDTO dto) {
        StoredProcedureQuery query = entityManager
                        .createStoredProcedureQuery(GeneralValue.SP_UPDTCONDUCTOR);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(1, dto.getActivo());
        query.setParameter(2, dto.getNombre());

        query.execute();
    }

    public void delete(String nombre) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_DELCONDUCTOR);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.setParameter(1, nombre);
        query.execute();
    }

    private List<ConductoresDTO> mapearConductores(List<?> resultados) {
        List<ConductoresDTO> conductores = new ArrayList<>();
        for (Object resultado : resultados) {
            Object[] columnas = (Object[]) resultado;
            ConductoresDTO dto = new ConductoresDTO();
            dto.setIdConductor(Objects.toString(columnas[0], null));
            dto.setNombre(Objects.toString(columnas[1], null));
            dto.setLicencia(Objects.toString(columnas[2], null));
            dto.setActivo(Objects.toString(columnas[3], null));
            conductores.add(dto);
        }
        return conductores;
    }
}
