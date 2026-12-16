package br.com.ifba.gestaoanimal.ocorrencia.service;

import br.com.ifba.gestaoanimal.enums.StatusOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.TipoOcorrenciaEnum;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.ocorrencia.entity.Ocorrencia;
import br.com.ifba.gestaoanimal.ocorrencia.repository.OcorrenciaIRepository;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OcorrenciaService implements OcorrenciaIService {

    @Autowired
    private OcorrenciaIRepository ocorrenciaRepository;

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Override
    @Transactional
    public Ocorrencia save(Ocorrencia ocorrencia) {
        if (ocorrencia == null)
            throw new IllegalArgumentException("Ocorrencia nao pode ser nula.");
        if (ocorrencia.getId() != null)
            throw new IllegalArgumentException("Ocorrencia nova nao deve ter ID.");
        if (ocorrencia.getTipo() == null)
            throw new IllegalArgumentException("Tipo de ocorrencia e obrigatorio.");
        if (ocorrencia.getUrgencia() == null)
            throw new IllegalArgumentException("Urgencia e obrigatoria.");
        if (ocorrencia.getRegistradaPor() == null)
            throw new IllegalArgumentException("Pessoa que registrou a ocorrencia e obrigatoria.");
        ocorrencia.setVoluntario(buscarPessoa(ocorrencia.getVoluntario()));
        if (ocorrencia.getStatus() == null)
            ocorrencia.setStatus(StatusOcorrenciaEnum.ABERTA);
        if (ocorrencia.getDataRegistro() == null)
            ocorrencia.setDataRegistro(LocalDateTime.now());
        if (ocorrencia.getDataAtendimento() != null
                && ocorrencia.getDataAtendimento().isBefore(ocorrencia.getDataRegistro()))
            throw new IllegalArgumentException("Data de atendimento nao pode ser anterior a data de registro.");
        return ocorrenciaRepository.save(ocorrencia);
    }

    @Override
    @Transactional
    public Ocorrencia update(Ocorrencia ocorrencia) {
        if (ocorrencia == null)
            throw new IllegalArgumentException("Ocorrencia nao pode ser nula.");
        if (ocorrencia.getId() == null)
            throw new IllegalArgumentException("ID e obrigatorio para atualizacao.");
        Ocorrencia original = ocorrenciaRepository.findById(ocorrencia.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrencia nao encontrada com id: " + ocorrencia.getId()));
        // Mantém quem registrou e a data de registro originais; copia o resto
        ocorrencia.setRegistradaPor(original.getRegistradaPor());
        ocorrencia.setDataRegistro(original.getDataRegistro());
        ocorrencia.setVoluntario(buscarPessoa(ocorrencia.getVoluntario()));
        if (ocorrencia.getTipo() == null)
            throw new IllegalArgumentException("Tipo de ocorrencia e obrigatorio.");
        if (ocorrencia.getUrgencia() == null)
            throw new IllegalArgumentException("Urgencia e obrigatoria.");
        if (ocorrencia.getStatus() == null)
            throw new IllegalArgumentException("Status e obrigatorio.");
        if (ocorrencia.getRegistradaPor() == null)
            throw new IllegalArgumentException("Pessoa que registrou a ocorrencia e obrigatoria.");
        if (ocorrencia.getDataRegistro() == null)
            throw new IllegalArgumentException("Data de registro e obrigatoria.");
        if (ocorrencia.getDataAtendimento() != null
                && ocorrencia.getDataAtendimento().isBefore(ocorrencia.getDataRegistro()))
            throw new IllegalArgumentException("Data de atendimento nao pode ser anterior a data de registro.");
        return ocorrenciaRepository.save(ocorrencia);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        if (!ocorrenciaRepository.existsById(id))
            throw new RecursoNaoEncontradoException("Ocorrencia nao encontrada com id: " + id);
        ocorrenciaRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Ocorrencia> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return ocorrenciaRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Ocorrencia findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrencia nao encontrada com id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Ocorrencia> findByStatus(StatusOcorrenciaEnum status) {
        if (status == null)
            throw new IllegalArgumentException("Status nao pode ser nulo.");
        return ocorrenciaRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Ocorrencia> findByTipo(TipoOcorrenciaEnum tipo) {
        if (tipo == null)
            throw new IllegalArgumentException("Tipo nao pode ser nulo.");
        return ocorrenciaRepository.findByTipo(tipo);
    }

    // Voluntário assume uma ocorrência aberta: fica atribuída a ele e passa para EM_ATENDIMENTO
    @Override
    @Transactional
    public Ocorrencia registrarAtendimento(Long id, Pessoa voluntario) {
        Ocorrencia ocorrencia = findById(id);
        if (voluntario == null || voluntario.getId() == null)
            throw new IllegalArgumentException("Voluntario e obrigatorio para registrar o atendimento.");
        if (ocorrencia.getStatus() != StatusOcorrenciaEnum.ABERTA)
            throw new IllegalStateException("So e possivel registrar atendimento de ocorrencia ABERTA (status atual: "
                    + ocorrencia.getStatus() + ").");
        if (ocorrencia.getVoluntario() != null && !ocorrencia.getVoluntario().getId().equals(voluntario.getId()))
            throw new IllegalStateException("Essa ocorrencia ja esta atribuida a outro voluntario.");
        ocorrencia.setVoluntario(voluntario);
        ocorrencia.setStatus(StatusOcorrenciaEnum.EM_ATENDIMENTO);
        ocorrencia.setDataAtendimento(LocalDateTime.now());
        return ocorrenciaRepository.save(ocorrencia);
    }

    // Voluntário só pode atualizar a ocorrência que está atribuída a ele (status e descrição)
    @Override
    @Transactional
    public Ocorrencia atualizarOcorrenciaAtribuida(Ocorrencia dados, Long pessoaId) {
        Ocorrencia ocorrencia = findById(dados.getId());
        if (ocorrencia.getVoluntario() == null || !ocorrencia.getVoluntario().getId().equals(pessoaId))
            throw new AccessDeniedException("Essa ocorrencia nao esta atribuida a voce.");
        if (dados.getStatus() == null)
            throw new IllegalArgumentException("Status e obrigatorio.");
        ocorrencia.setStatus(dados.getStatus());
        if (dados.getDescricao() != null)
            ocorrencia.setDescricao(dados.getDescricao());
        return ocorrenciaRepository.save(ocorrencia);
    }

    // Ocorrências atribuídas a um voluntário
    @Override
    @Transactional(readOnly = true)
    public List<Ocorrencia> findByVoluntario(Long pessoaId) {
        if (pessoaId == null)
            throw new IllegalArgumentException("Pessoa nao pode ser nula.");
        return ocorrenciaRepository.findByVoluntarioId(pessoaId);
    }

    // A pessoa chega só com o id; aqui buscamos o registro completo no banco
    private Pessoa buscarPessoa(Pessoa pessoa) {
        if (pessoa == null || pessoa.getId() == null)
            return null;
        return pessoaRepository.findById(pessoa.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + pessoa.getId()));
    }

    // Ocorrências que a pessoa registrou (tela "Registrar ocorrência" da pessoa comum)
    @Override
    @Transactional(readOnly = true)
    public List<Ocorrencia> findByRegistradaPor(Long pessoaId) {
        if (pessoaId == null)
            throw new IllegalArgumentException("Pessoa e obrigatoria.");
        return ocorrenciaRepository.findByRegistradaPorId(pessoaId);
    }
}
