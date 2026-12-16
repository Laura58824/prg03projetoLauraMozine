package br.com.ifba.gestaoanimal.adocao.service;

import br.com.ifba.gestaoanimal.adocao.entity.Adocao;
import br.com.ifba.gestaoanimal.adocao.repository.AdocaoRepository;
import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.repository.AnimalRepository;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdocaoService implements AdocaoIService {

    @Autowired
    private AdocaoRepository adocaoRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Override
    @Transactional
    public Adocao save(Adocao adocao) {
        if (adocao == null)
            throw new IllegalArgumentException("Adocao nao pode ser nula.");
        if (adocao.getId() != null)
            throw new IllegalArgumentException("Adocao nova nao deve ter ID.");
        if (adocao.getAnimal() == null)
            throw new IllegalArgumentException("Animal e obrigatorio.");
        if (adocao.getAdotante() == null)
            throw new IllegalArgumentException("Adotante e obrigatorio.");
        if (adocao.getResponsavel() == null)
            throw new IllegalArgumentException("Responsavel e obrigatorio.");

        Animal animal = animalRepository.findById(adocao.getAnimal().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal nao encontrado com id: " + adocao.getAnimal().getId()));
        if (animal.getStatus() == StatusAnimalEnum.ADOTADO)
            throw new IllegalStateException("Este animal ja foi adotado e ainda nao foi devolvido.");

        // Troca os objetos que chegaram só com id pelos registros completos do banco
        adocao.setAnimal(animal);
        adocao.setAdotante(buscarPessoa(adocao.getAdotante(), "Adotante"));
        adocao.setResponsavel(buscarPessoa(adocao.getResponsavel(), "Responsavel"));

        if (adocao.getStatus() == null)
            adocao.setStatus(StatusAdocaoEnum.PENDENTE);
        if (adocao.getDataAbertura() == null)
            adocao.setDataAbertura(LocalDate.now());
        return adocaoRepository.save(adocao);
    }

    @Override
    @Transactional
    public Adocao update(Adocao adocao) {
        if (adocao == null)
            throw new IllegalArgumentException("Adocao nao pode ser nula.");
        if (adocao.getId() == null)
            throw new IllegalArgumentException("ID e obrigatorio para atualizacao.");

        Adocao original = adocaoRepository.findById(adocao.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Adocao nao encontrada com id: " + adocao.getId()));

       
        adocao.setDataAbertura(original.getDataAbertura());
        adocao.setAnimal(original.getAnimal());
        adocao.setMensagemInteresse(original.getMensagemInteresse()); // escrita pelo interessado, não muda

     
        if (adocao.getAdotante() == null)
            throw new IllegalArgumentException("Adotante e obrigatorio.");
        if (adocao.getResponsavel() == null)
            throw new IllegalArgumentException("Responsavel e obrigatorio.");
        if (adocao.getStatus() == null)
            throw new IllegalArgumentException("Status e obrigatorio.");

        adocao.setAdotante(buscarPessoa(adocao.getAdotante(), "Adotante"));
        adocao.setResponsavel(buscarPessoa(adocao.getResponsavel(), "Responsavel"));

        if (adocao.getStatus() == StatusAdocaoEnum.CONCLUIDA) {
            Animal animal = adocao.getAnimal();
            animal.setStatus(StatusAnimalEnum.ADOTADO);
            animalRepository.save(animal);
            recusarOutrosPedidos(adocao);
        }

        return adocaoRepository.save(adocao);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        if (!adocaoRepository.existsById(id))
            throw new RecursoNaoEncontradoException("Adocao nao encontrada com id: " + id);
        adocaoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Adocao> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return adocaoRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Adocao findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return adocaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Adocao nao encontrada com id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Adocao> findByStatus(StatusAdocaoEnum status) {
        if (status == null)
            throw new IllegalArgumentException("Status nao pode ser nulo.");
        return adocaoRepository.findByStatus(status);
    }

    // Status em que o pedido ainda está "em andamento"
    private static final List<StatusAdocaoEnum> EM_ANDAMENTO = List.of(
            StatusAdocaoEnum.PENDENTE, StatusAdocaoEnum.ABERTA,
            StatusAdocaoEnum.EM_ANALISE, StatusAdocaoEnum.APROVADA);

    // O animal foi adotado: os outros pedidos em andamento para ele são recusados,
    // e quem pediu vê o motivo em "Minhas adoções".
    private void recusarOutrosPedidos(Adocao concluida) {
        List<Adocao> outros = adocaoRepository.findByAnimalIdAndStatusIn(concluida.getAnimal().getId(), EM_ANDAMENTO);
        for (Adocao outro : outros) {
            if (outro.getId().equals(concluida.getId()))
                continue;
            outro.setStatus(StatusAdocaoEnum.RECUSADA);
            outro.setMotivoRecusa("O animal foi adotado por outra pessoa.");
            adocaoRepository.save(outro);
        }
    }

    // "Quero adotar": a própria pessoa abre o pedido. Fica PENDENTE e sem responsável
    // até alguém da equipe analisar.
    @Override
    @Transactional
    public Adocao registrarInteresse(Long animalId, Pessoa adotante, String mensagem) {
        if (animalId == null)
            throw new IllegalArgumentException("Escolha o animal.");
        if (adotante == null || adotante.getId() == null)
            throw new IllegalStateException("Não foi possível identificar quem está pedindo a adoção. Faça login novamente.");

        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal nao encontrado com id: " + animalId));
        if (!Boolean.TRUE.equals(animal.getAtivo()) || animal.getStatus() != StatusAnimalEnum.DISPONIVEL)
            throw new IllegalStateException("Este animal não está disponível para adoção.");
        if (adocaoRepository.existsByAdotanteIdAndAnimalIdAndStatusIn(adotante.getId(), animalId, EM_ANDAMENTO))
            throw new IllegalStateException("Você já tem um pedido de adoção em andamento para este animal.");

        Adocao adocao = new Adocao();
        adocao.setAnimal(animal);
        adocao.setAdotante(adotante);
        adocao.setResponsavel(null);
        adocao.setMensagemInteresse(mensagem);
        adocao.setStatus(StatusAdocaoEnum.PENDENTE);
        adocao.setDataAbertura(LocalDate.now());
        return adocaoRepository.save(adocao);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Adocao> findByAdotante(Long adotanteId) {
        if (adotanteId == null)
            throw new IllegalArgumentException("Adotante e obrigatorio.");
        return adocaoRepository.findByAdotanteIdOrderByDataAberturaDesc(adotanteId);
    }

    // A pessoa chega só com o id; aqui buscamos o registro completo no banco
    private Pessoa buscarPessoa(Pessoa pessoa, String papel) {
        if (pessoa.getId() == null)
            throw new IllegalArgumentException(papel + " e obrigatorio.");
        return pessoaRepository.findById(pessoa.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(papel + " nao encontrado com id: " + pessoa.getId()));
    }
}
