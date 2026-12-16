package br.com.ifba.gestaoanimal.adocao.dto;

import br.com.ifba.gestaoanimal.adocao.entity.Adocao;
import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.Data;

// Dados enviados para abrir/editar uma adoção. Animal, adotante e responsável vêm só pelo id.
// A dataAbertura é preenchida pelo backend.
@Data
public class AdocaoRequestDTO {

    @NotNull(message = "O animal é obrigatório")
    private Long animalId;

    @NotNull(message = "O adotante é obrigatório")
    private Long adotanteId;

    // No cadastro feito pelo admin o service exige o responsável.
    // Na edição, se vier vazio, o controller usa quem está logado.
    private Long responsavelId;
    private StatusAdocaoEnum status;

    @PastOrPresent(message = "A data de conclusão não pode estar no futuro")
    private LocalDate dataConclusao;

    @Size(max = 255, message = "As observações devem ter no máximo 255 caracteres")
    private String observacoesEntrevista;

    @Size(max = 255, message = "O motivo da recusa deve ter no máximo 255 caracteres")
    private String motivoRecusa;

    public Adocao toEntity() {
        Adocao adocao = new Adocao();
        adocao.setStatus(status);
        adocao.setDataConclusao(dataConclusao);
        adocao.setObservacoesEntrevista(observacoesEntrevista);
        adocao.setMotivoRecusa(motivoRecusa);
        if (animalId != null) {
            Animal animal = new Animal();
            animal.setId(animalId);
            adocao.setAnimal(animal);
        }
        adocao.setAdotante(pessoaComId(adotanteId));
        adocao.setResponsavel(pessoaComId(responsavelId));
        return adocao;
    }

    private Pessoa pessoaComId(Long id) {
        if (id == null) {
            return null;
        }
        Pessoa pessoa = new Pessoa();
        pessoa.setId(id);
        return pessoa;
    }
}
