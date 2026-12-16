package br.com.ifba.gestaoanimal.usuario.service;

import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import br.com.ifba.gestaoanimal.perfilusuario.repository.PerfilUsuarioRepository;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import br.com.ifba.gestaoanimal.usuario.repository.UsuarioRepository;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements UsuarioIService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Autowired
    private PerfilUsuarioRepository perfilUsuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @Override
    @Transactional
    public Usuario save(Usuario usuario) {
        if (usuario == null)
            throw new IllegalArgumentException("Usuario nao pode ser nulo.");
        if (usuario.getLogin() == null || usuario.getLogin().isBlank())
            throw new IllegalArgumentException("Login e obrigatorio.");
        if (usuario.getSenha() == null || usuario.getSenha().isBlank())
            throw new IllegalArgumentException("Senha e obrigatoria.");
        if (usuarioRepository.findByLogin(usuario.getLogin()).isPresent())
            throw new IllegalStateException("Ja existe um usuario com esse login.");

        usuario.setPessoa(buscarPessoa(usuario.getPessoa()));
        usuario.setPerfil(buscarPerfil(usuario.getPerfil()));
        // Cada pessoa só pode ter um usuário (relação @OneToOne)
        if (usuarioRepository.findByPessoaId(usuario.getPessoa().getId()).isPresent())
            throw new IllegalStateException("Essa pessoa ja possui um usuario.");

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        usuario.setAtivo(true);
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario update(Usuario usuario) {
        if (usuario == null)
            throw new IllegalArgumentException("Usuario nao pode ser nulo.");
        Usuario original = findById(usuario.getId()); // 404 se não existir

        if (usuario.getLogin() == null || usuario.getLogin().isBlank())
            throw new IllegalArgumentException("Login e obrigatorio.");
        Optional<Usuario> mesmoLogin = usuarioRepository.findByLogin(usuario.getLogin());
        if (mesmoLogin.isPresent() && !mesmoLogin.get().getId().equals(original.getId()))
            throw new IllegalStateException("Ja existe um usuario com esse login.");

        PerfilUsuario novoPerfil = buscarPerfil(usuario.getPerfil());
        // Ninguém pode trocar o próprio perfil de acesso (evita o admin perder ou aumentar o próprio acesso)
        if (ehUsuarioLogado(original.getId()) && !novoPerfil.getId().equals(original.getPerfil().getId()))
            throw new IllegalStateException("Voce nao pode alterar o seu proprio perfil de acesso.");

        original.setLogin(usuario.getLogin());
        original.setPerfil(novoPerfil);
        original.setPessoa(buscarPessoa(usuario.getPessoa()));
        // Senha vazia = mantém a senha atual. Senha nova é sempre criptografada.
        if (usuario.getSenha() != null && !usuario.getSenha().isBlank())
            original.setSenha(passwordEncoder.encode(usuario.getSenha()));

        return usuarioRepository.save(original);
    }

    // Exclusão lógica: o usuário fica inativo e não consegue mais logar
    @Override
    @Transactional
    public void delete(Long id) {
        Usuario usuario = findById(id);
        if (!usuario.isAtivo())
            throw new IllegalStateException("Usuario ja esta inativo.");
        if (ehUsuarioLogado(id))
            throw new IllegalStateException("Voce nao pode desativar o seu proprio usuario.");
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Usuario> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return usuarioRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> findByAtivoTrue() {
        return usuarioRepository.findByAtivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado com id: " + id));
    }

    // Confere login (ou e-mail) e senha. Devolve null se estiver errado ou se o usuário estiver inativo.
    @Override
    @Transactional
    public Usuario autenticar(String login, String senha) {
        Optional<Usuario> usuarioOpt = usuarioRepository.buscarParaLogin(login);

        if (usuarioOpt.isEmpty()) {
            return null;
        }

        Usuario usuario = usuarioOpt.get();

        if (!usuario.isAtivo()) {
            return null;
        }

        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            return null;
        }

        usuario.setUltimoAcesso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        return usuario;
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario findByPessoaId(Long pessoaId) {
        if (pessoaId == null) {
            return null;
        }
        return usuarioRepository.findByPessoaId(pessoaId).orElse(null);
    }

    // Pessoa e perfil chegam só com o id; aqui buscamos os registros completos no banco
    private Pessoa buscarPessoa(Pessoa pessoa) {
        if (pessoa == null || pessoa.getId() == null)
            throw new IllegalArgumentException("Pessoa e obrigatoria.");
        return pessoaRepository.findById(pessoa.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + pessoa.getId()));
    }

    private PerfilUsuario buscarPerfil(PerfilUsuario perfil) {
        if (perfil == null || perfil.getId() == null)
            throw new IllegalArgumentException("Perfil e obrigatorio.");
        return perfilUsuarioRepository.findById(perfil.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Perfil nao encontrado com id: " + perfil.getId()));
    }

    // O próprio usuário troca a senha: precisa informar a senha atual
    @Override
    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = findById(usuarioId);
        if (senhaAtual == null || !passwordEncoder.matches(senhaAtual, usuario.getSenha()))
            throw new IllegalArgumentException("A senha atual esta incorreta.");
        if (novaSenha == null || novaSenha.length() < 6)
            throw new IllegalArgumentException("A nova senha deve ter pelo menos 6 caracteres.");
        if (passwordEncoder.matches(novaSenha, usuario.getSenha()))
            throw new IllegalArgumentException("A nova senha deve ser diferente da atual.");
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }

    // Confere se o id é do usuário que está fazendo a requisição
    private boolean ehUsuarioLogado(Long id) {
        Usuario logado = sessaoUsuario.getUsuarioLogado();
        return logado != null && logado.getId().equals(id);
    }
}
