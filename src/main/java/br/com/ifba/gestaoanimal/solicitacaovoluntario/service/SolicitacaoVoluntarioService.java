package br.com.ifba.gestaoanimal.solicitacaovoluntario.service;

import br.com.ifba.gestaoanimal.enums.StatusSolicitacaoEnum;
import br.com.ifba.gestaoanimal.enums.StatusVoluntarioEnum;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import br.com.ifba.gestaoanimal.perfilusuario.repository.PerfilUsuarioRepository;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.entity.SolicitacaoVoluntario;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.repository.SolicitacaoVoluntarioRepository;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import br.com.ifba.gestaoanimal.usuario.repository.UsuarioRepository;
import br.com.ifba.gestaoanimal.usuario.service.UsuarioIService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitacaoVoluntarioService implements SolicitacaoVoluntarioIService {

    private static final String SENHA_PADRAO_VOLUNTARIO = "voluntario123";

    @Autowired
    private SolicitacaoVoluntarioRepository solicitacaoVoluntarioRepository;

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Autowired
    private PerfilUsuarioRepository perfilUsuarioRepository;

    @Autowired
    private UsuarioIService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public SolicitacaoVoluntario save(SolicitacaoVoluntario solicitacao) {
        validarCamposObrigatorios(solicitacao);
        solicitacao.setSolicitante(buscarPessoa(solicitacao.getSolicitante().getId()));

        if (existeSolicitacaoPendente(solicitacao.getSolicitante().getId())) {
            throw new IllegalStateException(
                    "Essa pessoa já possui uma solicitação de voluntariado pendente de análise.");
        }

        if (solicitacao.getSolicitante().getStatusVoluntario() == StatusVoluntarioEnum.ATIVO) {
            throw new IllegalStateException("Essa pessoa já é voluntária ativa.");
        }

        if (solicitacao.getDataSolicitacao() == null) {
            solicitacao.setDataSolicitacao(LocalDateTime.now());
        }
        solicitacao.setStatus(StatusSolicitacaoEnum.PENDENTE);
        solicitacao.setDataResposta(null);
        solicitacao.setObservacaoAdmin(null);
        solicitacao.setAnalisadoPor(null);

        return solicitacaoVoluntarioRepository.save(solicitacao);
    }

    @Override
    @Transactional
    public SolicitacaoVoluntario update(SolicitacaoVoluntario solicitacao) {
        if (solicitacao.getId() == null) {
            throw new IllegalArgumentException("Informe o ID da solicitação para atualizar.");
        }
        SolicitacaoVoluntario original = findById(solicitacao.getId()); // lança 404 se não existir
        validarCamposObrigatorios(solicitacao);
        // Só solicitante e motivação são editáveis; status e dados da análise são mantidos
        original.setSolicitante(buscarPessoa(solicitacao.getSolicitante().getId()));
        original.setMotivacao(solicitacao.getMotivacao());
        return solicitacaoVoluntarioRepository.save(original);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SolicitacaoVoluntario> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return solicitacaoVoluntarioRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitacaoVoluntario> findByStatus(StatusSolicitacaoEnum status) {
        if (status == null) {
            throw new IllegalArgumentException("Informe o status para filtrar.");
        }
        return solicitacaoVoluntarioRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public SolicitacaoVoluntario findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Informe o ID da solicitação.");
        }
        return solicitacaoVoluntarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitacao nao encontrada com id: " + id));
    }

    @Override
    @Transactional
    public SolicitacaoVoluntario aprovar(Long id, Pessoa analisadoPor, String observacaoAdmin) {
        SolicitacaoVoluntario solicitacao = validarSolicitacaoParaAnalise(id, analisadoPor);

        solicitacao.setStatus(StatusSolicitacaoEnum.APROVADA);
        solicitacao.setDataResposta(LocalDateTime.now());
        solicitacao.setObservacaoAdmin(observacaoAdmin);
        solicitacao.setAnalisadoPor(analisadoPor);
        solicitacao = solicitacaoVoluntarioRepository.save(solicitacao);

        Pessoa solicitante = solicitacao.getSolicitante();
        solicitante.setStatusVoluntario(StatusVoluntarioEnum.ATIVO);
        solicitante = pessoaRepository.save(solicitante);

        garantirLoginDeVoluntario(solicitante);

        return solicitacao;
    }

    @Override
    @Transactional
    public SolicitacaoVoluntario recusar(Long id, Pessoa analisadoPor, String observacaoAdmin) {
        SolicitacaoVoluntario solicitacao = validarSolicitacaoParaAnalise(id, analisadoPor);

        solicitacao.setStatus(StatusSolicitacaoEnum.RECUSADA);
        solicitacao.setDataResposta(LocalDateTime.now());
        solicitacao.setObservacaoAdmin(observacaoAdmin);
        solicitacao.setAnalisadoPor(analisadoPor);
        return solicitacaoVoluntarioRepository.save(solicitacao);
    }


    private void validarCamposObrigatorios(SolicitacaoVoluntario solicitacao) {
        if (solicitacao == null) {
            throw new IllegalArgumentException("Solicitação inválida.");
        }
        if (solicitacao.getSolicitante() == null || solicitacao.getSolicitante().getId() == null) {
            throw new IllegalArgumentException("Selecione o solicitante.");
        }
        if (solicitacao.getMotivacao() == null || solicitacao.getMotivacao().isBlank()) {
            throw new IllegalArgumentException("Informe a motivação da solicitação.");
        }
    }

    private boolean existeSolicitacaoPendente(Long solicitanteId) {
        return solicitacaoVoluntarioRepository.findByStatus(StatusSolicitacaoEnum.PENDENTE).stream()
                .anyMatch(s -> s.getSolicitante() != null && solicitanteId.equals(s.getSolicitante().getId()));
    }

    private SolicitacaoVoluntario validarSolicitacaoParaAnalise(Long id, Pessoa analisadoPor) {
        if (id == null) {
            throw new IllegalArgumentException("Informe o ID da solicitação.");
        }
        if (analisadoPor == null || analisadoPor.getId() == null) {
            throw new IllegalStateException("Não foi possível identificar quem está analisando a solicitação. Faça login novamente.");
        }

        SolicitacaoVoluntario solicitacao = findById(id);
        if (solicitacao == null) {
            throw new IllegalArgumentException("Solicitação não encontrada.");
        }
        if (solicitacao.getStatus() != StatusSolicitacaoEnum.PENDENTE) {
            throw new IllegalStateException("Essa solicitação já foi analisada anteriormente (" + solicitacao.getStatus() + ").");
        }
        return solicitacao;
    }

    private void garantirLoginDeVoluntario(Pessoa pessoa) {
        PerfilUsuario perfilVoluntario = perfilUsuarioRepository.findByDescricao("Voluntário")
                .orElseThrow(() -> new IllegalStateException("Perfil 'Voluntário' não encontrado. Reinicie a aplicação."));

        Usuario usuario = usuarioService.findByPessoaId(pessoa.getId());

        if (usuario == null) {
            Usuario novo = new Usuario();
            novo.setLogin(pessoa.getCpf());
            novo.setSenha(SENHA_PADRAO_VOLUNTARIO);
            novo.setPessoa(pessoa);
            novo.setPerfil(perfilVoluntario);
            usuarioService.save(novo);
            // A senha não é mostrada no console por segurança
            System.out.println("[SolicitacaoVoluntario] Login criado para " + pessoa.getNome()
                    + " (login: CPF da pessoa).");
        } else if (usuario.getPerfil() != null
                && "Pessoa comum".equalsIgnoreCase(usuario.getPerfil().getDescricao())) {
            // Só quem é "Pessoa comum" passa a ser Voluntário.
            // Outros perfis (ex.: Administrador) não são trocados para não perderem acesso.
            usuario.setPerfil(perfilVoluntario);
            // Salva direto pelo repository para não mexer na senha (já criptografada) do usuário
            usuarioRepository.save(usuario);
            System.out.println("[SolicitacaoVoluntario] Perfil de " + pessoa.getNome() + " atualizado para Voluntário.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitacaoVoluntario> findBySolicitante(Long pessoaId) {
        if (pessoaId == null) {
            throw new IllegalArgumentException("Informe a pessoa.");
        }
        return solicitacaoVoluntarioRepository.findBySolicitanteId(pessoaId);
    }

    // O solicitante chega só com o id; aqui buscamos o registro completo no banco
    private Pessoa buscarPessoa(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + id));
    }
}
