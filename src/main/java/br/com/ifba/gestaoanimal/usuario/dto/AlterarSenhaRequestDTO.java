package br.com.ifba.gestaoanimal.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Corpo do PUT /api/usuarios/me/senha
@Data
public class AlterarSenhaRequestDTO {

    @NotBlank(message = "Informe a senha atual")
    private String senhaAtual;

    @NotBlank(message = "Informe a nova senha")
    @Size(min = 6, max = 100, message = "A nova senha deve ter entre 6 e 100 caracteres")
    private String novaSenha;
}
