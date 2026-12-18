package com.example.apigateway.repository;

import java.util.List;
import org.mockito.Mock;
import java.util.Collections;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import com.example.apigateway.dto.Rol;
import static org.mockito.Mockito.when;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import static org.mockito.Mockito.verify;
import com.example.apigateway.dto.UsuarioDTO;
import jakarta.persistence.StoredProcedureQuery;
import com.example.apigateway.values.GeneralValue;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class UsuariosRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private StoredProcedureQuery query;

    @InjectMocks
    private UsuariosRepository repository;

    private UsuarioDTO crearUsuario() {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setIdUsuario("1");
        dto.setUsuario("sebas");
        dto.setPassword("password123");
        dto.setNombreCompleto("Sebastian Diaz");
        dto.setRol(Rol.ADMIN);
        return dto;
    }

    @Test
    void findAll_DebeRetornarUsuarios() {
        Object[] columnas = {
                "1", "sebas", "password123", "ADMIN", "Sebastian Diaz"
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETUSUARIOS)).thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.singletonList(columnas));

        List<UsuarioDTO> resultado = repository.findAll();

        assertEquals(1, resultado.size());
        assertEquals("1", resultado.get(0).getIdUsuario());
        assertEquals("sebas", resultado.get(0).getUsuario());
        assertEquals(Rol.ADMIN, resultado.get(0).getRol());
        assertEquals("Sebastian Diaz",
                resultado.get(0).getNombreCompleto());

        verify(query).registerStoredProcedureParameter(
                1, void.class, ParameterMode.REF_CURSOR);
        verify(query).execute();
    }

    @Test
    void findAll_DebeRetornarListaVacia() {
        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETUSUARIOS)).thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<UsuarioDTO> resultado = repository.findAll();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(query).execute();
    }

    @Test
    void findByUsuario_DebeBuscarUsuario() {
        Object[] columnas = {
                "1", "sebas", "password123", "USER", "Sebastian Diaz"
        };

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_GETUSUARIO)).thenReturn(query);

        when(query.getResultList())
                .thenReturn(Collections.singletonList(columnas));

        List<UsuarioDTO> resultado = repository.findByUsuario("sebas");

        assertEquals(1, resultado.size());
        assertEquals("sebas", resultado.get(0).getUsuario());
        assertEquals(Rol.USER, resultado.get(0).getRol());

        verify(query).registerStoredProcedureParameter(
                1, void.class, ParameterMode.REF_CURSOR);
        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN);
        verify(query).setParameter(2, "sebas");
        verify(query).execute();
    }

    @Test
    void save_DebeRegistrarUsuario() {
        UsuarioDTO dto = crearUsuario();

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_SETUSUARIO)).thenReturn(query);

        repository.save(dto);

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                3, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                4, String.class, ParameterMode.IN);

        verify(query).setParameter(1, "sebas");
        verify(query).setParameter(2, "password123");
        verify(query).setParameter(3, "Sebastian Diaz");
        verify(query).setParameter(4, "ADMIN");

        verify(query).execute();
    }

    @Test
    void update_DebeActualizarUsuario() {
        UsuarioDTO dto = crearUsuario();

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_UPTUSUARIO)).thenReturn(query);

        repository.update(dto);

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                3, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                4, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                5, String.class, ParameterMode.IN);

        verify(query).setParameter(1, "1");
        verify(query).setParameter(2, "sebas");
        verify(query).setParameter(3, "password123");
        verify(query).setParameter(4, "Sebastian Diaz");
        verify(query).setParameter(5, "ADMIN");

        verify(query).execute();
    }

    @Test
    void updatePassword_DebeActualizarContrasena() {
        UsuarioDTO dto = crearUsuario();

        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_UPDTPASSWORD)).thenReturn(query);

        repository.updatePassword(dto);

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN);
        verify(query).registerStoredProcedureParameter(
                2, String.class, ParameterMode.IN);

        verify(query).setParameter(1, "sebas");
        verify(query).setParameter(2, "password123");

        verify(query).execute();
    }

    @Test
    void delete_DebeEliminarUsuario() {
        when(entityManager.createStoredProcedureQuery(
                GeneralValue.SP_DELUSUARIO)).thenReturn(query);

        repository.delete("sebas");

        verify(query).registerStoredProcedureParameter(
                1, String.class, ParameterMode.IN);

        verify(query).setParameter(1, "sebas");
        verify(query).execute();
    }
}
