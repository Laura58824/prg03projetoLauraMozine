package br.com.ifba.gestaoanimal.pessoa.dto;

import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.Data;

// Dados que a pessoa logada pode mudar em "Meus dados" (PUT /api/pessoas/me).
// Não tem CPF: ninguém troca o próprio CPF, então o backend mantém o que já está salvo.
@Data
public class MeusDadosRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    @Size(max = 100, message = "O e-mail deve ter no máximo 100 caracteres")
    private String email;

    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(regexp = "^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$", message = "Informe um telefone válido com DDD, ex.: (74) 99999-0000")
    private String telefone;

    @Size(max = 255, message = "O endereço deve ter no máximo 255 caracteres")
    private String endereco;

    @Past(message = "A data de nascimento deve estar no passado")
    private LocalDate dataNascimento;

    public Pessoa toEntity() {
        Pessoa pessoa = new Pessoa();
        pessoa.setNome(nome);
        pessoa.setEmail(email);
        pessoa.setTelefone(telefone);
        pessoa.setEndereco(endereco);
        pessoa.setDataNascimento(dataNascimento);
        return pessoa;
    }
}