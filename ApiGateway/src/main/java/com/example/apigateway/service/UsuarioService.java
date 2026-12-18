package com.example.apigateway.service;

import com.example.apigateway.dto.Rol;
import com.example.apigateway.dto.UsuarioDTO;
import com.example.apigateway.repository.UsuariosRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
public class UsuarioService implements UserDetailsService {

    @Autowired
    UsuariosRepository repository;

    @Autowired
    PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public List<UsuarioDTO> mostrar(){
        log.debug("Consultando todos los usuarios...");
        List<UsuarioDTO> usuarios = repository.findAll();
        log.info("Consulta de usuarios completada. Registros encontrados: {}",
                usuarios.size());
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public UsuarioDTO mostrarUsuario(String username) {
        log.debug("Buscando usuario por nombre...");
        List<UsuarioDTO> usuarios = repository.findByUsuario(username);
        log.info("Consulta de usuario completada");
        return usuarios.get(0);
    }

    @Transactional(readOnly = true)
    public void modificarPassword(String username, String password){
        log.debug("Buscando usuario...");
        List<UsuarioDTO> usuarios = repository.findByUsuario(username);
        UsuarioDTO usuario = usuarios.get(0);
        log.debug("Actualizando contraseña...");
        usuario.setPassword(encoder.encode(password));
        repository.updatePassword(usuario);
        log.info("Contraseña actualizada");
    }

    @Transactional(readOnly = true)
    public void borrarUsuario(String usuario){
        log.debug("Eliminando usuario...");
        repository.delete(usuario);
        log.info("Usuario eliminado exitosamente");
    }

    @Transactional
    public void editar(UsuarioDTO dto) {
        log.info("Iniciando actualización de conductor...");
        repository.update(dto);
        log.info("Conductor actualizado correctamente");
    }

    @Transactional
    public void registrar(UsuarioDTO dto) {
        log.info("Iniciando registro de conductor...");
        dto.setRol(Rol.USER);
        repository.save(dto);
        log.info("Conductor registrado correctamente");
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UsuarioDTO usuario = mostrarUsuario(username);

        return User.builder()
                .username(usuario.getUsuario())
                .password(usuario.getPassword())
                .roles(usuario.getRol().name())
                .build();
    }
}
