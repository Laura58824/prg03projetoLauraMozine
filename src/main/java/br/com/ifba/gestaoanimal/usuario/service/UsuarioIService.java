package br.com.ifba.gestaoanimal.usuario.service;

import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UsuarioIService {
    Usuario save(Usuario usuario);
    Usuario update(Usuario usuario);
    void delete(Long id);
    Page<Usuario> findAll(Pageable pageable);
    List<Usuario> findByAtivoTrue();
    Usuario findById(Long id);
    Usuario autenticar(String login, String senha);
    Usuario findByPessoaId(Long pessoaId);

    void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha);
}