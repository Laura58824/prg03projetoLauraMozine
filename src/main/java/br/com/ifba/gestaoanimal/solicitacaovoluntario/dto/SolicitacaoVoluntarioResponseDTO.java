package br.com.ifba.gestaoanimal.solicitacaovoluntario.dto;

import br.com.ifba.gestaoanimal.enums.StatusSolicitacaoEnum;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.entity.SolicitacaoVoluntario;
import java.time.LocalDateTime;
import lombok.Data;

// Dados de uma solicitação de voluntariado devolvidos pela API (pessoas só com id e nome)
@Data
public class SolicitacaoVoluntarioResponseDTO {

    private Long id;
    private LocalDateTime dataSolicitacao;
    private String motivacao;
    private StatusSolicitacaoEnum status;
    private LocalDateTime dataResposta;
    private String observacaoAdmin;
    private Long solicitanteId;
    private String solicitanteNome;
    private Long analisadoPorId;
    private String analisadoPorNome;

    public static SolicitacaoVoluntarioResponseDTO fromEntity(SolicitacaoVoluntario s) {
        SolicitacaoVoluntarioResponseDTO dto = new SolicitacaoVoluntarioResponseDTO();
        dto.setId(s.getId());
        dto.setDataSolicitacao(s.getDataSolicitacao());
        dto.setMotivacao(s.getMotivacao());
        dto.setStatus(s.getStatus());
        dto.setDataResposta(s.getDataResposta());
        dto.setObservacaoAdmin(s.getObservacaoAdmin());
        if (s.getSolicitante() != null) {
            dto.setSolicitanteId(s.getSolicitante().getId());
            dto.setSolicitanteNome(s.getSolicitante().getNome());
        }
        if (s.getAnalisadoPor() != null) {
            dto.setAnalisadoPorId(s.getAnalisadoPor().getId());
            dto.setAnalisadoPorNome(s.getAnalisadoPor().getNome());
        }
        return dto;
    }
}
