package br.com.ifba.gestaoanimal.animal.dto;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.PorteEnum;
import br.com.ifba.gestaoanimal.enums.SexoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import java.time.LocalDate;
import lombok.Data;

// Dados de um animal devolvidos pela API (a ocorrência vai só como id, sem o objeto inteiro)
@Data
public class AnimalResponseDTO {

    private Long id;
    private String nome;
    private EspecieEnum especie;
    private String raca;
    private SexoEnum sexo;
    private Integer idadeEstimada;
    private PorteEnum porte;
    private String temperamento;
    private String necessidadesEspeciais;
    private StatusAnimalEnum status;
    private LocalDate dataEntrada;
    private Long ocorrenciaId;
    private Boolean ativo;
    private boolean temFoto; // a imagem é buscada em GET /api/animais/{id}/foto

    public static AnimalResponseDTO fromEntity(Animal animal) {
        AnimalResponseDTO dto = new AnimalResponseDTO();
        dto.setId(animal.getId());
        dto.setNome(animal.getNome());
        dto.setEspecie(animal.getEspecie());
        dto.setRaca(animal.getRaca());
        dto.setSexo(animal.getSexo());
        dto.setIdadeEstimada(animal.getIdadeEstimada());
        dto.setPorte(animal.getPorte());
        dto.setTemperamento(animal.getTemperamento());
        dto.setNecessidadesEspeciais(animal.getNecessidadesEspeciais());
        dto.setStatus(animal.getStatus());
        dto.setDataEntrada(animal.getDataEntrada());
        dto.setOcorrenciaId(animal.getOcorrencia() != null ? animal.getOcorrencia().getId() : null);
        dto.setAtivo(animal.getAtivo());
        dto.setTemFoto(animal.getFotoTipo() != null);
        return dto;
    }
}
