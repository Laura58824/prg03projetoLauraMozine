package br.com.ifba.gestaoanimal.config;

import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import br.com.ifba.gestaoanimal.perfilusuario.repository.PerfilUsuarioRepository;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import br.com.ifba.gestaoanimal.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Cria (ou atualiza) os perfis e o usuário admin sempre que a aplicação sobe
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private PerfilUsuarioRepository perfilUsuarioRepository;

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String ADMIN_LOGIN = "admin";
    private static final String ADMIN_CPF = "00000000000";

    // Senha inicial do admin: vem da variável de ambiente ADMIN_SENHA (se não existir, usa admin123)
    @Value("${ADMIN_SENHA:admin123}")
    private String adminSenhaPadrao;

    // Administrador pode tudo
    private static final String PERMISSOES_ADMIN = String.join(",",
            "VISUALIZAR_ANIMAL", "CADASTRAR_ANIMAL", "EDITAR_ANIMAL", "DESATIVAR_ANIMAL",
            "VISUALIZAR_PESSOA", "CADASTRAR_PESSOA", "EDITAR_PESSOA", "DESATIVAR_PESSOA",
            "VISUALIZAR_ADOCAO", "CADASTRAR_ADOCAO", "EDITAR_ADOCAO", "DESATIVAR_ADOCAO",
            "VISUALIZAR_OCORRENCIA", "CADASTRAR_OCORRENCIA", "EDITAR_OCORRENCIA", "DESATIVAR_OCORRENCIA",
            "ATENDER_OCORRENCIA", "ATUALIZAR_OCORRENCIA_ATRIBUIDA",
            "VISUALIZAR_REGISTRO_SAUDE", "CADASTRAR_REGISTRO_SAUDE", "EDITAR_REGISTRO_SAUDE", "DESATIVAR_REGISTRO_SAUDE",
            "GERENCIAR_DOACAO", "GERENCIAR_USUARIO", "APROVAR_VOLUNTARIO",
            "VISUALIZAR_PROPRIA_SOLICITACAO", "EDITAR_PROPRIOS_DADOS",
            "VISUALIZAR_LOG_AUDITORIA", "GERENCIAR_NECESSIDADE");

    // Voluntário: só o que foi definido na tabela de permissões do projeto
    private static final String PERMISSOES_VOLUNTARIO = String.join(",",
            "VISUALIZAR_ANIMAL",                 // ver animais disponíveis e detalhes
            "VISUALIZAR_OCORRENCIA",             // ver ocorrências
            "VISUALIZAR_PROPRIA_SOLICITACAO",    // ver suas solicitações de voluntariado
            "EDITAR_PROPRIOS_DADOS",             // atualizar seus próprios dados
            "ATENDER_OCORRENCIA",                // registrar atendimento de ocorrência
            "ATUALIZAR_OCORRENCIA_ATRIBUIDA");   // atualizar ocorrência atribuída a ele

    // Pessoa comum: quem se cadastra sozinha pela tela "Criar conta"
    private static final String PERMISSOES_PESSOA_COMUM = String.join(",",
            "VISUALIZAR_ANIMAL_DISPONIVEL",      // conhecer os animais disponíveis para adoção
            "SOLICITAR_ADOCAO",                  // demonstrar interesse em adotar e acompanhar
            "VISUALIZAR_NECESSIDADE",            // ver necessidades e orientações de doação
            "SOLICITAR_VOLUNTARIADO",            // pedir para ser voluntário
            "REGISTRAR_PROPRIA_OCORRENCIA",      // denunciar maus-tratos/abandono e acompanhar as suas
            "REALIZAR_DOACAO",                   // avisar uma doação e acompanhar se foi recebida
            "VISUALIZAR_PROPRIA_SOLICITACAO",    // acompanhar o pedido de voluntariado
            "EDITAR_PROPRIOS_DADOS");            // atualizar seus próprios dados

    @Override
    public void run(String... args) {
        ajustarBanco();
        PerfilUsuario perfilAdmin = seedPerfil("Administrador", PERMISSOES_ADMIN);
        seedPerfil("Voluntário", PERMISSOES_VOLUNTARIO);
        seedPerfil("Pessoa comum", PERMISSOES_PESSOA_COMUM);
        Pessoa pessoaAdmin = seedPessoaAdmin();
        seedUsuarioAdmin(perfilAdmin, pessoaAdmin);
    }

    // Cria o perfil se não existir. Se já existir, atualiza as permissões
    // (assim um banco antigo recebe as permissões novas sem precisar apagar nada)
    private PerfilUsuario seedPerfil(String descricao, String permissoes) {
        PerfilUsuario perfil = perfilUsuarioRepository.findByDescricao(descricao)
                .orElseGet(PerfilUsuario::new);
        perfil.setDescricao(descricao);
        perfil.setPermissoes(permissoes);
        return perfilUsuarioRepository.save(perfil);
    }

    private Pessoa seedPessoaAdmin() {
        if (pessoaRepository.existsByCpf(ADMIN_CPF)) {
            return pessoaRepository.findByNomeContainingIgnoreCase("Administrador do Sistema")
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                    "CPF admin ja existe, mas a Pessoa nao foi encontrada."));
        }

        Pessoa pessoa = new Pessoa();
        pessoa.setNome("Administrador do Sistema");
        pessoa.setCpf(ADMIN_CPF);
        pessoa.setAtivo(true);
        System.out.println("[DataSeeder] Pessoa 'Administrador do Sistema' criada.");
        return pessoaRepository.save(pessoa);
    }

    private void seedUsuarioAdmin(PerfilUsuario perfilAdmin, Pessoa pessoaAdmin) {
        if (usuarioRepository.findByLogin(ADMIN_LOGIN).isPresent()) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(ADMIN_LOGIN);
        usuario.setSenha(passwordEncoder.encode(adminSenhaPadrao));
        usuario.setAtivo(true);
        usuario.setPessoa(pessoaAdmin);
        usuario.setPerfil(perfilAdmin);
        usuarioRepository.save(usuario);

        // A senha não é mostrada no console por segurança
        System.out.println("[DataSeeder] Usuario admin criado. Login: " + ADMIN_LOGIN);
    }

    // Ajustes no banco que o ddl-auto=update não faz sozinho: ele cria tabelas e colunas novas,
    // mas não altera o que já existe. Podem rodar toda vez (se já estiver certo, o PostgreSQL não faz nada).
    private void ajustarBanco() {
        // 1) O pedido de adoção feito pela pessoa comum nasce sem responsável: a coluna precisa aceitar vazio.
        executarAjuste("ALTER TABLE adocao ALTER COLUMN responsavel_id DROP NOT NULL");
        // 2) Quando a tabela adocao foi criada, o status PENDENTE ainda não existia no StatusAdocaoEnum.
        //    O Hibernate criou uma regra (CHECK) só com os status daquela época e não atualiza essa regra,
        //    então o banco recusava qualquer adoção PENDENTE. A regra é removida; quem confere o status é o enum.
        executarAjuste("ALTER TABLE adocao DROP CONSTRAINT IF EXISTS adocao_status_check");
        // 3) As doações cadastradas antes de existir o status foram recebidas pela equipe.
        executarAjuste("UPDATE doacao SET status = 'RECEBIDA' WHERE status IS NULL");
    }

    private void executarAjuste(String sql) {
        try {
            jdbcTemplate.execute(sql);
        } catch (Exception e) {
            System.out.println("[DataSeeder] Nao foi possivel executar \"" + sql + "\": " + e.getMessage());
        }
    }
}
