package com.example.apigateway.dto;

import com.example.apigateway.dto.groups.Actualizar;
import com.example.apigateway.dto.groups.ActualizarPassword;
import com.example.apigateway.dto.groups.Guardar;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UsuarioDTO {

    @NotBlank(message = "El ID es obligatorio", groups = Actualizar.class)
    @Pattern(regexp = "^[0-9]+$", message = "El ID tiene que ser numérico")
    private String idUsuario;
    @NotBlank(message = "El usuario es obligatorio", groups = {Guardar.class, Actualizar.class, ActualizarPassword.class})
    private String usuario;
    @NotBlank(message = "La contraseña es obligatoria", groups = {Guardar.class, Actualizar.class, ActualizarPassword.class})
    private String password;
    @NotBlank(message = "El nombre completo es obligatorio", groups = {Guardar.class, Actualizar.class})
    private String nombreCompleto;
    @NotNull(message = "El rol es obligatorio", groups = Actualizar.class)
    private Rol rol;
}
