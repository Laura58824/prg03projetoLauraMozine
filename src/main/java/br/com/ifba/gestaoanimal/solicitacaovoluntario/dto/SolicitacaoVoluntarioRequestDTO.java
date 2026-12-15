package br.com.ifba.gestaoanimal.solicitacaovoluntario.dto;

import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.entity.SolicitacaoVoluntario;
import jakarta.validation.constraints.*;
import lombok.Data;

// Dados enviados para registrar/editar uma solicitação de voluntariado.
// Status, datas e quem analisou são controlados pelo backend.
@Data
public class SolicitacaoVoluntarioRequestDTO {

    @NotNull(message = "O solicitante é obrigatório")
    private Long solicitanteId;

    @NotBlank(message = "A motivação é obrigatória")
    @Size(max = 255, message = "A motivação deve ter no máximo 255 caracteres")
    private String motivacao;

    public SolicitacaoVoluntario toEntity() {
        SolicitacaoVoluntario solicitacao = new SolicitacaoVoluntario();
        solicitacao.setMotivacao(motivacao);
        if (solicitanteId != null) {
            Pessoa solicitante = new Pessoa();
            solicitante.setId(solicitanteId);
            solicitacao.setSolicitante(solicitante);
        }
        return solicitacao;
    }
}
