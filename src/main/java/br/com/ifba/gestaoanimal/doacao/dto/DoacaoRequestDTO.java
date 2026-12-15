package br.com.ifba.gestaoanimal.doacao.dto;

import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

// Dados enviados para registrar/editar uma doação. O doador vem só pelo id.
@Data
public class DoacaoRequestDTO {

    @NotNull(message = "O tipo de doação é obrigatório")
    private TipoDoacaoEnum tipo;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String descricao;

    @Positive(message = "O valor da doação deve ser positivo")
    private BigDecimal valor;

    @Positive(message = "A quantidade deve ser positiva")
    private Double quantidade;

    @Size(max = 20, message = "A unidade deve ter no máximo 20 caracteres")
    private String unidade;

    @NotNull(message = "A data da doação é obrigatória")
    @PastOrPresent(message = "A data da doação não pode estar no futuro")
    private LocalDate data;

    @NotNull(message = "O doador é obrigatório")
    private Long doadorId;

    public Doacao toEntity() {
        Doacao doacao = new Doacao();
        doacao.setTipo(tipo);
        doacao.setDescricao(descricao);
        doacao.setValor(valor);
        doacao.setQuantidade(quantidade);
        doacao.setUnidade(unidade);
        doacao.setData(data);
        if (doadorId != null) {
            Pessoa doador = new Pessoa();
            doador.setId(doadorId);
            doacao.setDoador(doador);
        }
        return doacao;
    }
}
