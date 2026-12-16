package br.com.ifba.gestaoanimal.animal.dto;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.PorteEnum;
import br.com.ifba.gestaoanimal.enums.SexoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import br.com.ifba.gestaoanimal.ocorrencia.entity.Ocorrencia;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.Data;

// Dados enviados para cadastrar/editar um animal.
// A ocorrência de origem vem só pelo id (ocorrenciaId), e não como objeto completo.
@Data
public class AnimalRequestDTO {

    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotNull(message = "A espécie é obrigatória")
    private EspecieEnum especie;

    @Size(max = 100, message = "A raça deve ter no máximo 100 caracteres")
    private String raca;

    @NotNull(message = "O sexo é obrigatório")
    private SexoEnum sexo;

    @PositiveOrZero(message = "A idade estimada não pode ser negativa")
    @Max(value = 50, message = "A idade estimada deve ser no máximo 50 anos")
    private Integer idadeEstimada;
    private PorteEnum porte;

    @Size(max = 255, message = "O temperamento deve ter no máximo 255 caracteres")
    private String temperamento;

    @Size(max = 255, message = "As necessidades especiais devem ter no máximo 255 caracteres")
    private String necessidadesEspeciais;

    @NotNull(message = "O status é obrigatório")
    private StatusAnimalEnum status;

    @PastOrPresent(message = "A data de entrada não pode estar no futuro")
    private LocalDate dataEntrada;

    @Positive(message = "Ocorrência inválida")
    private Long ocorrenciaId;

    public Animal toEntity() {
        Animal animal = new Animal();
        animal.setNome(nome);
        animal.setEspecie(especie);
        // raça em branco é salva como "Desconhecida"
        animal.setRaca(raca == null || raca.isBlank() ? "Desconhecida" : raca.trim());
        animal.setSexo(sexo);
        animal.setIdadeEstimada(idadeEstimada);
        animal.setPorte(porte);
        animal.setTemperamento(temperamento);
        animal.setNecessidadesEspeciais(necessidadesEspeciais);
        animal.setStatus(status);
        animal.setDataEntrada(dataEntrada);
        // Só o id da ocorrência: o service busca a ocorrência completa no banco
        if (ocorrenciaId != null) {
            Ocorrencia ocorrencia = new Ocorrencia();
            ocorrencia.setId(ocorrenciaId);
            animal.setOcorrencia(ocorrencia);
        }
        return animal;
    }
}