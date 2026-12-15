package br.com.ifba.gestaoanimal.usuario.util;

import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import br.com.ifba.gestaoanimal.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Antes guardava o usuário logado numa variável estática (funcionava só no Swing, com um usuário por vez).
// Na API cada requisição tem seu próprio usuário, então agora ele é lido do Spring Security.
@Component
public class SessaoUsuario {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Devolve o usuário que fez a requisição atual (ou null se ninguém estiver logado)
    public Usuario getUsuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return usuarioRepository.findByLogin(auth.getName()).orElse(null);
    }

    // Verifica se o usuário da requisição atual tem uma permissão do perfil
    public boolean temPermissao(String permissao) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equalsIgnoreCase(permissao));
    }
}
