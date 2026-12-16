package br.com.ifba.gestaoanimal.solicitacaovoluntario.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// "Quero ser voluntário": a pessoa logada só escreve a motivação.
// O solicitante é sempre ela mesma.
@Data
public class MinhaSolicitacaoRequestDTO {

    @NotBlank(message = "Conte por que você quer ser voluntário(a)")
    @Size(max = 500, message = "A motivação deve ter no máximo 500 caracteres")
    private String motivacao;
}
