package br.com.ifba.gestaoanimal.adocao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// Formulário "Quero adotar" da pessoa comum (POST /api/adocoes/interesse).
// O adotante é sempre a pessoa logada, então não vem no corpo.
@Data
public class InteresseAdocaoRequestDTO {

    @NotNull(message = "Escolha o animal")
    private Long animalId;

    @NotBlank(message = "Conte um pouco por que você quer adotar")
    @Size(max = 500, message = "A mensagem deve ter no máximo 500 caracteres")
    private String mensagem;
}
