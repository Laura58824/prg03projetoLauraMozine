package br.com.ifba.gestaoanimal.necessidade.dto;

import br.com.ifba.gestaoanimal.necessidade.entity.OrientacaoDoacao;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class OrientacaoDoacaoRequestDTO {

    @NotBlank(message = "O título é obrigatório")
    @Size(max = 100, message = "O título deve ter no máximo 100 caracteres")
    private String titulo;

    @NotBlank(message = "O texto é obrigatório")
    @Size(max = 1000, message = "O texto deve ter no máximo 1000 caracteres")
    private String texto;

    public OrientacaoDoacao toEntity() {
        OrientacaoDoacao orientacao = new OrientacaoDoacao();
        orientacao.setTitulo(titulo);
        orientacao.setTexto(texto);
        return orientacao;
    }
}
