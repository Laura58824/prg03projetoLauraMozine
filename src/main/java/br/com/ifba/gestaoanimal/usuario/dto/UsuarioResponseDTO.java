package br.com.ifba.gestaoanimal.usuario.dto;

import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

// Dados de um usuário devolvidos pela API. A senha NUNCA é devolvida.
// As permissões vão como lista para o frontend saber quais telas/botões mostrar.
@Data
public class UsuarioResponseDTO {

    private Long id;
    private String login;
    private boolean ativo;
    private LocalDateTime ultimoAcesso;
    private Long pessoaId;
    private String pessoaNome;
    private Long perfilId;
    private String perfilDescricao;
    private List<String> permissoes;

    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setLogin(usuario.getLogin());
        dto.setAtivo(usuario.isAtivo());
        dto.setUltimoAcesso(usuario.getUltimoAcesso());
        if (usuario.getPessoa() != null) {
            dto.setPessoaId(usuario.getPessoa().getId());
            dto.setPessoaNome(usuario.getPessoa().getNome());
        }
        List<String> permissoes = new ArrayList<>();
        if (usuario.getPerfil() != null) {
            dto.setPerfilId(usuario.getPerfil().getId());
            dto.setPerfilDescricao(usuario.getPerfil().getDescricao());
            if (usuario.getPerfil().getPermissoes() != null) {
                for (String p : usuario.getPerfil().getPermissoes().split(",")) {
                    if (!p.isBlank()) {
                        permissoes.add(p.trim());
                    }
                }
            }
        }
        dto.setPermissoes(permissoes);
        return dto;
    }
}
