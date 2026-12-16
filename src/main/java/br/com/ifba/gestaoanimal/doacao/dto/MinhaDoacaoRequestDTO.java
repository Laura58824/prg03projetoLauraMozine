package br.com.ifba.gestaoanimal.doacao.dto;

import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Data;

// "Quero doar" da pessoa comum (POST /api/doacoes/minhas).
// O doador é sempre ela mesma e a data é hoje; a doação fica AGUARDANDO até a equipe confirmar.
@Data
public class MinhaDoacaoRequestDTO {

    @NotNull(message = "Escolha o tipo de doação")
    private TipoDoacaoEnum tipo;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String descricao;

    @Positive(message = "O valor deve ser maior que zero")
    private BigDecimal valor;

    @Positive(message = "A quantidade deve ser maior que zero")
    private Double quantidade;

    @Size(max = 20, message = "A unidade deve ter no máximo 20 caracteres")
    private String unidade;

    // Opcional: para qual necessidade da página "Como doar" a pessoa está doando
    private Long necessidadeId;
}
