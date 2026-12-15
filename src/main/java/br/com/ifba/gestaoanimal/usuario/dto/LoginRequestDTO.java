package br.com.ifba.gestaoanimal.usuario.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// Corpo do POST /api/auth/login
@Data
public class LoginRequestDTO {

    @NotBlank(message = "Informe o login")
    private String login;

    @NotBlank(message = "Informe a senha")
    private String senha;
}
