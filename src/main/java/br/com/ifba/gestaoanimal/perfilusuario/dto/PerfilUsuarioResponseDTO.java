package br.com.ifba.gestaoanimal.perfilusuario.dto;

import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import lombok.Data;

@Data
public class PerfilUsuarioResponseDTO {

    private Long id;
    private String descricao;
    private String permissoes;

    public static PerfilUsuarioResponseDTO fromEntity(PerfilUsuario perfil) {
        PerfilUsuarioResponseDTO dto = new PerfilUsuarioResponseDTO();
        dto.setId(perfil.getId());
        dto.setDescricao(perfil.getDescricao());
        dto.setPermissoes(perfil.getPermissoes());
        return dto;
    }
}
