package br.com.ifba.gestaoanimal.perfilusuario.dto;

import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import jakarta.validation.constraints.*;
import lombok.Data;

// Dados enviados para criar/editar um perfil. Permissões separadas por vírgula (ex: "VISUALIZAR_ANIMAL,CADASTRAR_ANIMAL")
@Data
public class PerfilUsuarioRequestDTO {

    @NotBlank(message = "A descrição do perfil é obrigatória")
    @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres")
    private String descricao;
    private String permissoes;

    public PerfilUsuario toEntity() {
        PerfilUsuario perfil = new PerfilUsuario();
        perfil.setDescricao(descricao);
        perfil.setPermissoes(permissoes);
        return perfil;
    }
}
