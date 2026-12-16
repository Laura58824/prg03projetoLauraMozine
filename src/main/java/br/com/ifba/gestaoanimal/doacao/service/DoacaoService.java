package br.com.ifba.gestaoanimal.doacao.service;

import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.doacao.repository.DoacaoRepository;
import br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DoacaoService implements DoacaoIService {

    @Autowired
    private DoacaoRepository doacaoRepository;

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Override
    @Transactional
    public Doacao save(Doacao doacao) {
        validar(doacao);
        // cadastrada pela equipe = já recebida; avisada pelo site chega como AGUARDANDO
        if (doacao.getStatus() == null)
            doacao.setStatus(StatusDoacaoEnum.RECEBIDA);
        return doacaoRepository.save(doacao);
    }

    @Override
    @Transactional
    public Doacao update(Doacao doacao) {
        if (doacao.getId() == null) {
            throw new IllegalArgumentException("Doação sem ID não pode ser atualizada.");
        }
        Doacao original = doacaoRepository.findById(doacao.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Doação não encontrada com id: " + doacao.getId()));
        validar(doacao);
        // status vazio mantém o que estava; a necessidade escolhida pela pessoa não muda
        if (doacao.getStatus() == null)
            doacao.setStatus(original.getStatus() != null ? original.getStatus() : StatusDoacaoEnum.RECEBIDA);
        doacao.setNecessidadeTitulo(original.getNecessidadeTitulo());
        return doacaoRepository.save(doacao);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        }
        if (!doacaoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Doação não encontrada com id: " + id);
        }
        doacaoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Doacao findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        }
        return doacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Doação não encontrada com id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Doacao> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return doacaoRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doacao> findByDoador(Long doadorId) {
        return doacaoRepository.findByDoadorId(doadorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doacao> findByTipo(TipoDoacaoEnum tipo) {
        return doacaoRepository.findByTipo(tipo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doacao> findByPeriodo(LocalDate inicio, LocalDate fim) {
        return doacaoRepository.findByDataBetween(inicio, fim);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doacao> findByStatus(StatusDoacaoEnum status) {
        if (status == null)
            throw new IllegalArgumentException("Informe o status.");
        return doacaoRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doacao> findMinhas(Long pessoaId) {
        return doacaoRepository.findByDoadorIdOrderByDataDescIdDesc(pessoaId);
    }

    // A equipe recebeu a doação avisada pelo site
    @Override
    @Transactional
    public Doacao confirmarRecebimento(Long id) {
        Doacao doacao = findById(id);
        if (doacao.getStatus() != StatusDoacaoEnum.AGUARDANDO)
            throw new IllegalStateException("Só dá para confirmar doações que estão aguardando.");
        doacao.setStatus(StatusDoacaoEnum.RECEBIDA);
        doacao.setData(LocalDate.now()); // a data passa a ser a do recebimento
        return doacaoRepository.save(doacao);
    }

    private void validar(Doacao doacao) {
        if (doacao.getDoador() == null || doacao.getDoador().getId() == null) {
            throw new IllegalArgumentException("Selecione o doador.");
        }
        // O doador chega só com o id; buscamos o registro completo no banco
        doacao.setDoador(pessoaRepository.findById(doacao.getDoador().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Doador nao encontrado com id: " + doacao.getDoador().getId())));
        if (doacao.getTipo() == null) {
            throw new IllegalArgumentException("Selecione o tipo de doação.");
        }
        if (doacao.getData() == null) {
            throw new IllegalArgumentException("Informe a data da doação.");
        }
        if (doacao.getData().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da doação não pode ser futura.");
        }

        if (doacao.getTipo() == TipoDoacaoEnum.FINANCEIRA) {
            if (doacao.getValor() == null || doacao.getValor().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Informe um valor válido para doação financeira.");
            }
            doacao.setQuantidade(null);
            doacao.setUnidade(null);
        } else {
            if (doacao.getQuantidade() == null || doacao.getQuantidade() <= 0) {
                throw new IllegalArgumentException("Informe uma quantidade válida para a doação.");
            }
            if (doacao.getUnidade() == null || doacao.getUnidade().isBlank()) {
                throw new IllegalArgumentException("Informe a unidade de medida (ex: kg, unidades, litros).");
            }
            doacao.setValor(null);
        }
    }
}