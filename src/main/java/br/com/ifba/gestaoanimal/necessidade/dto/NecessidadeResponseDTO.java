package br.com.ifba.gestaoanimal.necessidade.dto;

import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.necessidade.entity.Necessidade;
import lombok.Data;

@Data
public class NecessidadeResponseDTO {

    private Long id;
    private String titulo;
    private String descricao;
    private TipoDoacaoEnum tipo;
    private Boolean urgente;

    public static NecessidadeResponseDTO fromEntity(Necessidade necessidade) {
        NecessidadeResponseDTO dto = new NecessidadeResponseDTO();
        dto.setId(necessidade.getId());
        dto.setTitulo(necessidade.getTitulo());
        dto.setDescricao(necessidade.getDescricao());
        dto.setTipo(necessidade.getTipo());
        dto.setUrgente(necessidade.getUrgente());
        return dto;
    }
}
