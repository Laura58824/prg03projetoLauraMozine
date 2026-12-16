package br.com.ifba.gestaoanimal.necessidade.dto;

import br.com.ifba.gestaoanimal.necessidade.entity.OrientacaoDoacao;
import lombok.Data;

@Data
public class OrientacaoDoacaoResponseDTO {

    private Long id;
    private String titulo;
    private String texto;

    public static OrientacaoDoacaoResponseDTO fromEntity(OrientacaoDoacao orientacao) {
        OrientacaoDoacaoResponseDTO dto = new OrientacaoDoacaoResponseDTO();
        dto.setId(orientacao.getId());
        dto.setTitulo(orientacao.getTitulo());
        dto.setTexto(orientacao.getTexto());
        return dto;
    }
}
