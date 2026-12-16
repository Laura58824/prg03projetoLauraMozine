package br.com.ifba.gestaoanimal.adocao.dto;

import br.com.ifba.gestaoanimal.adocao.entity.Adocao;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import java.time.LocalDate;
import lombok.Data;

// Dados de uma adoção devolvidos pela API.
// Em vez dos objetos completos, manda só id e nome do animal e das pessoas envolvidas.
@Data
public class AdocaoResponseDTO {

    private Long id;
    private LocalDate dataAbertura;
    private LocalDate dataConclusao;
    private StatusAdocaoEnum status;
    private String observacoesEntrevista;
    private String motivoRecusa;
    private String mensagemInteresse;
    private Long animalId;
    private String animalNome;
    private Long adotanteId;
    private String adotanteNome;
    private Long responsavelId;
    private String responsavelNome;

    public static AdocaoResponseDTO fromEntity(Adocao adocao) {
        AdocaoResponseDTO dto = new AdocaoResponseDTO();
        dto.setId(adocao.getId());
        dto.setDataAbertura(adocao.getDataAbertura());
        dto.setDataConclusao(adocao.getDataConclusao());
        dto.setStatus(adocao.getStatus());
        dto.setObservacoesEntrevista(adocao.getObservacoesEntrevista());
        dto.setMotivoRecusa(adocao.getMotivoRecusa());
        dto.setMensagemInteresse(adocao.getMensagemInteresse());
        if (adocao.getAnimal() != null) {
            dto.setAnimalId(adocao.getAnimal().getId());
            dto.setAnimalNome(adocao.getAnimal().getNome());
        }
        if (adocao.getAdotante() != null) {
            dto.setAdotanteId(adocao.getAdotante().getId());
            dto.setAdotanteNome(adocao.getAdotante().getNome());
        }
        if (adocao.getResponsavel() != null) {
            dto.setResponsavelId(adocao.getResponsavel().getId());
            dto.setResponsavelNome(adocao.getResponsavel().getNome());
        }
        return dto;
    }
}
