package br.com.ifba.gestaoanimal.usuario.repository;

import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByLogin(String login);
    List<Usuario> findByAtivoTrue();
 Optional<Usuario> findByPessoaId(Long pessoaId);  

    // Usuários cuja pessoa tem esse e-mail (para entrar com o e-mail)
    List<Usuario> findByPessoaEmailIgnoreCase(String email);

    // Usado no login: procura pelo login (CPF ou "admin"); se não achar e o texto
    // for um e-mail, procura pelo e-mail da pessoa. Só aceita se houver uma conta com esse e-mail.
    default Optional<Usuario> buscarParaLogin(String loginOuEmail) {
        if (loginOuEmail == null || loginOuEmail.isBlank()) {
            return Optional.empty();
        }
        String texto = loginOuEmail.trim();
        Optional<Usuario> porLogin = findByLogin(texto);
        if (porLogin.isPresent() || !texto.contains("@")) {
            return porLogin;
        }
        List<Usuario> porEmail = findByPessoaEmailIgnoreCase(texto);
        return porEmail.size() == 1 ? Optional.of(porEmail.get(0)) : Optional.empty();
    }
}
