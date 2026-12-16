package br.com.ifba.gestaoanimal.usuario.service;

import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import br.com.ifba.gestaoanimal.perfilusuario.repository.PerfilUsuarioRepository;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.service.PessoaIService;
import br.com.ifba.gestaoanimal.usuario.dto.CadastroRequestDTO;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cadastro feito pela própria pessoa: cria a Pessoa e o Usuario com o perfil "Pessoa comum".
// Fica numa transação só: se der erro no usuário, a pessoa também não é salva.
@Service
public class CadastroService {

    public static final String PERFIL_PESSOA_COMUM = "Pessoa comum";

    @Autowired
    private PessoaIService pessoaService;

    @Autowired
    private UsuarioIService usuarioService;

    @Autowired
    private PerfilUsuarioRepository perfilUsuarioRepository;

    @Transactional
    public Usuario cadastrar(CadastroRequestDTO dto) {
        PerfilUsuario perfil = perfilUsuarioRepository.findByDescricao(PERFIL_PESSOA_COMUM)
                .orElseThrow(() -> new IllegalStateException("Perfil 'Pessoa comum' não encontrado. Reinicie a aplicação."));

        Pessoa pessoa = new Pessoa();
        pessoa.setNome(dto.getNome().trim());
        pessoa.setCpf(dto.getCpf());
        pessoa.setEmail(dto.getEmail().trim());
        pessoa.setTelefone(dto.getTelefone());
        pessoa = pessoaService.save(pessoa); // já confere se o CPF existe

        Usuario usuario = new Usuario();
        usuario.setLogin(dto.getCpf()); // login = CPF
        usuario.setSenha(dto.getSenha()); // o UsuarioService criptografa
        usuario.setPessoa(pessoa);
        usuario.setPerfil(perfil);
        return usuarioService.save(usuario);
    }
}
