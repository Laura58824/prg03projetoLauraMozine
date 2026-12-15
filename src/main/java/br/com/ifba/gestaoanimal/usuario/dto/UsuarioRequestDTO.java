package br.com.ifba.gestaoanimal.usuario.dto;

import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import jakarta.validation.constraints.*;
import lombok.Data;

// Dados enviados para criar/editar um usuário. Na edição, senha vazia mantém a senha atual.
@Data
public class UsuarioRequestDTO {

    @NotBlank(message = "O login é obrigatório")
    @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres")
    private String login;

    @Pattern(regexp = "^$|^.{6,100}$", message = "A senha deve ter entre 6 e 100 caracteres")
    private String senha;

    @NotNull(message = "A pessoa é obrigatória")
    private Long pessoaId;

    @NotNull(message = "O perfil é obrigatório")
    private Long perfilId;

    public Usuario toEntity() {
        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(senha);
        if (pessoaId != null) {
            Pessoa pessoa = new Pessoa();
            pessoa.setId(pessoaId);
            usuario.setPessoa(pessoa);
        }
        if (perfilId != null) {
            PerfilUsuario perfil = new PerfilUsuario();
            perfil.setId(perfilId);
            usuario.setPerfil(perfil);
        }
        return usuario;
    }
}
