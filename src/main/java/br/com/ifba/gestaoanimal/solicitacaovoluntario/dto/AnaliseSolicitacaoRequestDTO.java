package br.com.ifba.gestaoanimal.solicitacaovoluntario.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// Corpo (opcional) enviado ao aprovar ou recusar uma solicitação de voluntariado
@Data
public class AnaliseSolicitacaoRequestDTO {

    @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres")
    private String observacaoAdmin;
}
