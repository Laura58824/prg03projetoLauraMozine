package br.com.ifba.gestaoanimal.doacao.dto;

import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

// Dados de uma doação devolvidos pela API (doador só com id e nome)
@Data
public class DoacaoResponseDTO {

    private Long id;
    private TipoDoacaoEnum tipo;
    private String descricao;
    private BigDecimal valor;
    private Double quantidade;
    private String unidade;
    private LocalDate data;
    private Long doadorId;
    private String doadorNome;
    private StatusDoacaoEnum status;
    private String necessidadeTitulo;

    public static DoacaoResponseDTO fromEntity(Doacao doacao) {
        DoacaoResponseDTO dto = new DoacaoResponseDTO();
        dto.setId(doacao.getId());
        dto.setTipo(doacao.getTipo());
        dto.setDescricao(doacao.getDescricao());
        dto.setValor(doacao.getValor());
        dto.setQuantidade(doacao.getQuantidade());
        dto.setUnidade(doacao.getUnidade());
        dto.setData(doacao.getData());
        // doações antigas (sem status) foram recebidas pela equipe
        dto.setStatus(doacao.getStatus() != null ? doacao.getStatus() : StatusDoacaoEnum.RECEBIDA);
        dto.setNecessidadeTitulo(doacao.getNecessidadeTitulo());
        if (doacao.getDoador() != null) {
            dto.setDoadorId(doacao.getDoador().getId());
            dto.setDoadorNome(doacao.getDoador().getNome());
        }
        return dto;
    }
}
