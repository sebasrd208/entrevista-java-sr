package com.example.apigateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JWTRequestDTO {

    @NotBlank(message = "El método HTTP es obligatorio")
    @Pattern(
            regexp = "GET|POST|PUT|PATCH|DELETE",
            message = "Método HTTP no permitido"
    )
    private String method;

    @NotBlank(message = "La ruta es obligatoria")
    private String path;
}
