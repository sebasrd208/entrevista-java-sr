package com.example.ordenes.repository;

import com.example.ordenes.dto.Estado;
import com.example.ordenes.dto.OrdenDTO;
import com.example.ordenes.values.GeneralValue;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class OrdenRepository {

    @Autowired
    EntityManager entityManager;

    public List<OrdenDTO> findAll() {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETORDENES);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.execute();

        return mapearOrdenes(query.getResultList());
    }

    public List<OrdenDTO> findById(String idOrden) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETORDEN);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, idOrden);

        query.execute();

        return mapearOrdenes(query.getResultList());
    }

    public List<OrdenDTO> findByEstado(Estado estado) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETESTADO);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, estado.name());

        query.execute();

        return mapearOrdenes(query.getResultList());
    }

    public List<OrdenDTO> findByCreado(String creado) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETCREADO);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, creado);

        query.execute();

        return mapearOrdenes(query.getResultList());
    }

    public List<OrdenDTO> findByActualizado(String actualizado) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETACTUALIZADO);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, actualizado);

        query.execute();

        return mapearOrdenes(query.getResultList());
    }

    public List<OrdenDTO> findByOrigen(String origen) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETORIGEN);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, origen);

        query.execute();

        return mapearOrdenes(query.getResultList());
    }

    public List<OrdenDTO> findByDestino(String destino) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETDESTINO);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, destino);

        query.execute();

        return mapearOrdenes(query.getResultList());
    }

    public void save(OrdenDTO dto) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_SETORDEN);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(3,
                String.class, ParameterMode.IN);

        query.setParameter(1, dto.getEstado().name());
        query.setParameter(2, dto.getOrigen());
        query.setParameter(3, dto.getDestino());

        query.execute();
    }

    public void update(OrdenDTO dto) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_UPDTORDEN);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(1, dto.getIdOrden());
        query.setParameter(2, dto.getEstado().name());

        query.execute();
    }

    public void delete(String idOrden) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_DELORDEN);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.setParameter(1, idOrden);

        query.execute();
    }

    private List<OrdenDTO> mapearOrdenes(List<?> resultados) {
        List<OrdenDTO> ordenes = new ArrayList<>();
        for (Object resultado : resultados) {
            Object[] columnas = (Object[]) resultado;
            OrdenDTO dto = new OrdenDTO();
            dto.setIdOrden(Objects.toString(columnas[0], null));
            dto.setEstado(Estado.valueOf(Objects.toString(columnas[1], null)));
            dto.setOrigen(Objects.toString(columnas[2], null));
            dto.setDestino(Objects.toString(columnas[3], null));
            dto.setCreado(Objects.toString(columnas[4], null));
            dto.setActualizado(Objects.toString(columnas[5], null));
            ordenes.add(dto);
        }
        return ordenes;
    }
}
