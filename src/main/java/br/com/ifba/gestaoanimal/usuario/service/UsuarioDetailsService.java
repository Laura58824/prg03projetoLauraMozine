package br.com.ifba.gestaoanimal.usuario.service;

import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import br.com.ifba.gestaoanimal.usuario.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Ensina o Spring Security a buscar o usuário na tabela "usuario".
// As permissões do perfil (texto separado por vírgula) viram as "authorities" checadas no @PreAuthorize.
@Service
public class UsuarioDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado."));

        List<GrantedAuthority> permissoes = new ArrayList<>();
        if (usuario.getPerfil() != null && usuario.getPerfil().getPermissoes() != null) {
            for (String p : usuario.getPerfil().getPermissoes().split(",")) {
                if (!p.isBlank()) {
                    permissoes.add(new SimpleGrantedAuthority(p.trim()));
                }
            }
        }

        return User.withUsername(usuario.getLogin())
                .password(usuario.getSenha())
                .authorities(permissoes)
                .disabled(!usuario.isAtivo()) // usuário desativado não consegue logar
                .build();
    }
}
