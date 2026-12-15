package br.com.ifba.gestaoanimal.ocorrencia.dto;

import br.com.ifba.gestaoanimal.enums.StatusOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.TipoOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.UrgenciaEnum;
import br.com.ifba.gestaoanimal.ocorrencia.entity.Ocorrencia;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import lombok.Data;

// Dados enviados para registrar/editar uma ocorrência.
// Quem registrou (registradaPor) e a dataRegistro são preenchidos pelo backend com o usuário logado.
@Data
public class OcorrenciaRequestDTO {

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String descricao;

    @Size(max = 255, message = "O endereço deve ter no máximo 255 caracteres")
    private String endereco;

    @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres")
    private String bairro;

    @NotNull(message = "O tipo da ocorrência é obrigatório")
    private TipoOcorrenciaEnum tipo;

    @NotNull(message = "A urgência é obrigatória")
    private UrgenciaEnum urgencia;
    private StatusOcorrenciaEnum status;

    @PastOrPresent(message = "A data de atendimento não pode estar no futuro")
    private LocalDateTime dataAtendimento;
    private Long voluntarioId;

    public Ocorrencia toEntity() {
        Ocorrencia ocorrencia = new Ocorrencia();
        ocorrencia.setDescricao(descricao);
        ocorrencia.setEndereco(endereco);
        ocorrencia.setBairro(bairro);
        ocorrencia.setTipo(tipo);
        ocorrencia.setUrgencia(urgencia);
        ocorrencia.setStatus(status);
        ocorrencia.setDataAtendimento(dataAtendimento);
        if (voluntarioId != null) {
            Pessoa voluntario = new Pessoa();
            voluntario.setId(voluntarioId);
            ocorrencia.setVoluntario(voluntario);
        }
        return ocorrencia;
    }
}
