package br.com.ifba.gestaoanimal.registrosaude.dto;

import br.com.ifba.gestaoanimal.enums.TipoProcedimentoEnum;
import br.com.ifba.gestaoanimal.registrosaude.entity.RegistroSaude;
import java.time.LocalDate;
import lombok.Data;

// Dados de um registro de saúde devolvidos pela API (animal e responsável só com id e nome)
@Data
public class RegistroSaudeResponseDTO {

    private Long id;
    private TipoProcedimentoEnum tipo;
    private String descricao;
    private LocalDate dataRealizacao;
    private LocalDate dataProximaDose;
    private String observacoes;
    private Long animalId;
    private String animalNome;
    private Long responsavelId;
    private String responsavelNome;

    public static RegistroSaudeResponseDTO fromEntity(RegistroSaude registro) {
        RegistroSaudeResponseDTO dto = new RegistroSaudeResponseDTO();
        dto.setId(registro.getId());
        dto.setTipo(registro.getTipo());
        dto.setDescricao(registro.getDescricao());
        dto.setDataRealizacao(registro.getDataRealizacao());
        dto.setDataProximaDose(registro.getDataProximaDose());
        dto.setObservacoes(registro.getObservacoes());
        if (registro.getAnimal() != null) {
            dto.setAnimalId(registro.getAnimal().getId());
            dto.setAnimalNome(registro.getAnimal().getNome());
        }
        if (registro.getResponsavel() != null) {
            dto.setResponsavelId(registro.getResponsavel().getId());
            dto.setResponsavelNome(registro.getResponsavel().getNome());
        }
        return dto;
    }
}
