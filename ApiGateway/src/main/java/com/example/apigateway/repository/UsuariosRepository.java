package com.example.apigateway.repository;

import java.util.List;
import java.util.Objects;
import java.util.ArrayList;
import com.example.apigateway.dto.Rol;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import com.example.apigateway.dto.UsuarioDTO;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Repository;
import com.example.apigateway.values.GeneralValue;
import org.springframework.beans.factory.annotation.Autowired;

@Repository
public class UsuariosRepository {

    @Autowired
    EntityManager entityManager;

    public List<UsuarioDTO> findAll() {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETUSUARIOS);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.execute();

        return mapearUsuarios(query.getResultList());
    }

    public List<UsuarioDTO> findByUsuario(String usuario) {
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_GETUSUARIO);

        query.registerStoredProcedureParameter(1,
                void.class, ParameterMode.REF_CURSOR);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(2, usuario);

        query.execute();

        return mapearUsuarios(query.getResultList());
    }

    public void save(UsuarioDTO dto) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_SETUSUARIO);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(3,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(4,
                String.class, ParameterMode.IN);

        query.setParameter(1, dto.getUsuario());
        query.setParameter(2, dto.getPassword());
        query.setParameter(3, dto.getNombreCompleto());
        query.setParameter(4, dto.getRol().name());

        query.execute();
    }

    public void update(UsuarioDTO dto) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_UPTUSUARIO);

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

        query.setParameter(1, dto.getIdUsuario());
        query.setParameter(2, dto.getUsuario());
        query.setParameter(3, dto.getPassword());
        query.setParameter(4, dto.getNombreCompleto());
        query.setParameter(5, dto.getRol().name());

        query.execute();
    }

    public void updatePassword(UsuarioDTO dto) {

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_UPDTPASSWORD);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter(2,
                String.class, ParameterMode.IN);

        query.setParameter(1, dto.getUsuario());
        query.setParameter(2, dto.getPassword());

        query.execute();
    }

    public void delete(String usuario){
        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery(GeneralValue.SP_DELUSUARIO);

        query.registerStoredProcedureParameter(1,
                String.class, ParameterMode.IN);

        query.setParameter(1, usuario);

        query.execute();
    }

    private List<UsuarioDTO> mapearUsuarios(List<?> resultados) {
        List<UsuarioDTO> usuarios = new ArrayList<>();
        for (Object resultado : resultados) {
            Object[] columnas = (Object[]) resultado;
            UsuarioDTO dto = new UsuarioDTO();
            dto.setIdUsuario(Objects.toString(columnas[0], null));
            dto.setUsuario(Objects.toString(columnas[1], null));
            dto.setPassword(Objects.toString(columnas[2], null));
            dto.setRol(Rol.valueOf(Objects.toString(columnas[3], null)));
            dto.setNombreCompleto(Objects.toString(columnas[4], null));
            usuarios.add(dto);
        }
        return usuarios;
    }

}
