package br.com.ifba.gestaoanimal.registrosaude.dto;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.enums.TipoProcedimentoEnum;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.registrosaude.entity.RegistroSaude;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.Data;

// Dados enviados para cadastrar/editar um registro de saúde. Animal e responsável vêm só pelo id.
@Data
public class RegistroSaudeRequestDTO {

    @NotNull(message = "O animal é obrigatório")
    private Long animalId;

    @NotNull(message = "O tipo de procedimento é obrigatório")
    private TipoProcedimentoEnum tipo;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String descricao;

    @PastOrPresent(message = "A data de realização não pode estar no futuro")
    private LocalDate dataRealizacao;
    private LocalDate dataProximaDose;
    private Long responsavelId;

    @Size(max = 255, message = "As observações devem ter no máximo 255 caracteres")
    private String observacoes;

    public RegistroSaude toEntity() {
        RegistroSaude registro = new RegistroSaude();
        registro.setTipo(tipo);
        registro.setDescricao(descricao);
        registro.setDataRealizacao(dataRealizacao);
        registro.setDataProximaDose(dataProximaDose);
        registro.setObservacoes(observacoes);
        if (animalId != null) {
            Animal animal = new Animal();
            animal.setId(animalId);
            registro.setAnimal(animal);
        }
        if (responsavelId != null) {
            Pessoa responsavel = new Pessoa();
            responsavel.setId(responsavelId);
            registro.setResponsavel(responsavel);
        }
        return registro;
    }
}
