package br.com.ifba.gestaoanimal.necessidade.service;

import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.necessidade.entity.OrientacaoDoacao;
import br.com.ifba.gestaoanimal.necessidade.repository.OrientacaoDoacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrientacaoDoacaoService implements OrientacaoDoacaoIService {

    @Autowired
    private OrientacaoDoacaoRepository orientacaoRepository;

    @Override
    @Transactional
    public OrientacaoDoacao save(OrientacaoDoacao orientacao) {
        if (orientacao == null)
            throw new IllegalArgumentException("Orientacao nao pode ser nula.");
        if (orientacao.getId() != null)
            throw new IllegalArgumentException("Orientacao nova nao deve ter ID.");
        return orientacaoRepository.save(orientacao);
    }

    @Override
    @Transactional
    public OrientacaoDoacao update(OrientacaoDoacao orientacao) {
        if (orientacao == null || orientacao.getId() == null)
            throw new IllegalArgumentException("ID e obrigatorio para atualizacao.");
        OrientacaoDoacao original = findById(orientacao.getId()); // 404 se não existir
        original.setTitulo(orientacao.getTitulo());
        original.setTexto(orientacao.getTexto());
        return orientacaoRepository.save(original);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id); // 404 se não existir
        orientacaoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrientacaoDoacao> findAll(Pageable pageable) {
        return orientacaoRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public OrientacaoDoacao findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return orientacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Orientacao nao encontrada com id: " + id));
    }
}
