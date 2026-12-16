package br.com.ifba.gestaoanimal.necessidade.service;

import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.necessidade.entity.Necessidade;
import br.com.ifba.gestaoanimal.necessidade.repository.NecessidadeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NecessidadeService implements NecessidadeIService {

    @Autowired
    private NecessidadeRepository necessidadeRepository;

    @Override
    @Transactional
    public Necessidade save(Necessidade necessidade) {
        if (necessidade == null)
            throw new IllegalArgumentException("Necessidade nao pode ser nula.");
        if (necessidade.getId() != null)
            throw new IllegalArgumentException("Necessidade nova nao deve ter ID.");
        if (necessidade.getUrgente() == null)
            necessidade.setUrgente(false);
        return necessidadeRepository.save(necessidade);
    }

    @Override
    @Transactional
    public Necessidade update(Necessidade necessidade) {
        if (necessidade == null || necessidade.getId() == null)
            throw new IllegalArgumentException("ID e obrigatorio para atualizacao.");
        Necessidade original = findById(necessidade.getId()); // 404 se não existir
        original.setTitulo(necessidade.getTitulo());
        original.setDescricao(necessidade.getDescricao());
        original.setTipo(necessidade.getTipo());
        original.setUrgente(necessidade.getUrgente() != null && necessidade.getUrgente());
        return necessidadeRepository.save(original);
    }

    // Exclusão de verdade: necessidade atendida não precisa ficar guardada
    @Override
    @Transactional
    public void delete(Long id) {
        findById(id); // 404 se não existir
        necessidadeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Necessidade> findAll(Pageable pageable) {
        return necessidadeRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Necessidade findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return necessidadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade nao encontrada com id: " + id));
    }
}
