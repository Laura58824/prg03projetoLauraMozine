package br.com.ifba.gestaoanimal.pessoa.dto;

import br.com.ifba.gestaoanimal.enums.StatusVoluntarioEnum;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import java.time.LocalDate;
import lombok.Data;

// Dados de uma pessoa devolvidos pela API (sem o Usuario vinculado)
@Data
public class PessoaResponseDTO {

    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String telefone;
    private String rua;
    private String numero;
    private String bairro;
    private String cidade;
    private String estado;
    private LocalDate dataNascimento;
    private LocalDate dataCadastro;
    private Boolean ativo;
    private StatusVoluntarioEnum statusVoluntario;

    // Converte a entidade em DTO de resposta
    public static PessoaResponseDTO fromEntity(Pessoa pessoa) {
        PessoaResponseDTO dto = new PessoaResponseDTO();
        dto.setId(pessoa.getId());
        dto.setNome(pessoa.getNome());
        dto.setCpf(pessoa.getCpf());
        dto.setEmail(pessoa.getEmail());
        dto.setTelefone(pessoa.getTelefone());
        dto.setRua(pessoa.getRua());
        dto.setNumero(pessoa.getNumero());
        dto.setBairro(pessoa.getBairro());
        dto.setCidade(pessoa.getCidade());
        dto.setEstado(pessoa.getEstado());
        dto.setDataNascimento(pessoa.getDataNascimento());
        dto.setDataCadastro(pessoa.getDataCadastro());
        dto.setAtivo(pessoa.getAtivo());
        dto.setStatusVoluntario(pessoa.getStatusVoluntario());
        return dto;
    }
}
