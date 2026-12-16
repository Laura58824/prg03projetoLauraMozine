package br.com.ifba.gestaoanimal.ocorrencia.dto;

import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.StatusOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.TipoOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.UrgenciaEnum;
import br.com.ifba.gestaoanimal.ocorrencia.entity.Ocorrencia;
import java.time.LocalDateTime;
import lombok.Data;

// Dados de uma ocorrência devolvidos pela API (pessoas só com id e nome)
@Data
public class OcorrenciaResponseDTO {

    private Long id;
    private String descricao;
    private EspecieEnum especieAnimal;
    private String rua;
    private String numero;
    private String bairro;
    private String cidade;
    private String estado;
    private TipoOcorrenciaEnum tipo;
    private UrgenciaEnum urgencia;
    private StatusOcorrenciaEnum status;
    private LocalDateTime dataRegistro;
    private LocalDateTime dataAtendimento;
    private Long registradaPorId;
    private String registradaPorNome;
    private Long voluntarioId;
    private String voluntarioNome;

    public static OcorrenciaResponseDTO fromEntity(Ocorrencia ocorrencia) {
        OcorrenciaResponseDTO dto = new OcorrenciaResponseDTO();
        dto.setId(ocorrencia.getId());
        dto.setDescricao(ocorrencia.getDescricao());
        dto.setEspecieAnimal(ocorrencia.getEspecieAnimal());
        dto.setRua(ocorrencia.getRua());
        dto.setNumero(ocorrencia.getNumero());
        dto.setBairro(ocorrencia.getBairro());
        dto.setCidade(ocorrencia.getCidade());
        dto.setEstado(ocorrencia.getEstado());
        dto.setTipo(ocorrencia.getTipo());
        dto.setUrgencia(ocorrencia.getUrgencia());
        dto.setStatus(ocorrencia.getStatus());
        dto.setDataRegistro(ocorrencia.getDataRegistro());
        dto.setDataAtendimento(ocorrencia.getDataAtendimento());
        if (ocorrencia.getRegistradaPor() != null) {
            dto.setRegistradaPorId(ocorrencia.getRegistradaPor().getId());
            dto.setRegistradaPorNome(ocorrencia.getRegistradaPor().getNome());
        }
        if (ocorrencia.getVoluntario() != null) {
            dto.setVoluntarioId(ocorrencia.getVoluntario().getId());
            dto.setVoluntarioNome(ocorrencia.getVoluntario().getNome());
        }
        return dto;
    }
}
