package br.com.ifba.gestaoanimal.pessoa.dto;

import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.Data;
import org.hibernate.validator.constraints.br.CPF;

// Dados que o frontend envia para cadastrar/editar uma pessoa.
// Não tem id, ativo, dataCadastro nem statusVoluntario: esses campos são controlados pelo backend.
@Data
public class PessoaRequestDTO {
  
    
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotBlank(message = "O CPF é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 números, sem pontos e traço")
    @CPF(message = "CPF inválido")
    private String cpf;
   
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    @Size(max = 100, message = "O e-mail deve ter no máximo 100 caracteres")
    private String email;

     @NotBlank(message = "O telefone é obrigatório")
    @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
    private String telefone;

    @Size(max = 255, message = "O endereço deve ter no máximo 255 caracteres")
    private String endereco;

    @Past(message = "A data de nascimento deve estar no passado")
    private LocalDate dataNascimento;

    // Converte o DTO na entidade que o service sabe salvar
    public Pessoa toEntity() {
        Pessoa pessoa = new Pessoa();
        pessoa.setNome(nome);
        pessoa.setCpf(cpf);
        pessoa.setEmail(email);
        pessoa.setTelefone(telefone);
        pessoa.setEndereco(endereco);
        pessoa.setDataNascimento(dataNascimento);
        return pessoa;
    }
}
