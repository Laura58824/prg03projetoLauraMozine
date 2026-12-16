package br.com.ifba.gestaoanimal.necessidade.dto;

import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.necessidade.entity.Necessidade;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class NecessidadeRequestDTO {

    @NotBlank(message = "O título é obrigatório")
    @Size(max = 100, message = "O título deve ter no máximo 100 caracteres")
    private String titulo;

    @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
    private String descricao;

    @NotNull(message = "O tipo é obrigatório")
    private TipoDoacaoEnum tipo;

    private Boolean urgente;

    public Necessidade toEntity() {
        Necessidade necessidade = new Necessidade();
        necessidade.setTitulo(titulo);
        necessidade.setDescricao(descricao);
        necessidade.setTipo(tipo);
        necessidade.setUrgente(urgente != null && urgente);
        return necessidade;
    }
}
