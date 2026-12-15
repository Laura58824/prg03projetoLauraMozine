package br.com.ifba.gestaoanimal.registrosaude.service;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.repository.AnimalRepository;
import br.com.ifba.gestaoanimal.enums.TipoProcedimentoEnum;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import br.com.ifba.gestaoanimal.registrosaude.entity.RegistroSaude;
import br.com.ifba.gestaoanimal.registrosaude.repository.RegistroSaudeRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroSaudeService implements RegistroSaudeIService {

    @Autowired
    private RegistroSaudeRepository registroSaudeRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Override
    @Transactional
    public RegistroSaude save(RegistroSaude registroSaude) {
        if (registroSaude == null)
            throw new IllegalArgumentException("RegistroSaude nao pode ser nulo.");
        if (registroSaude.getId() != null)
            throw new IllegalArgumentException("RegistroSaude novo nao deve ter ID.");
        if (registroSaude.getAnimal() == null)
            throw new IllegalArgumentException("Animal e obrigatorio.");
        if (registroSaude.getTipo() == null)
            throw new IllegalArgumentException("Tipo de procedimento e obrigatorio.");
        if (registroSaude.getDataRealizacao() == null)
            registroSaude.setDataRealizacao(LocalDate.now());
        if (registroSaude.getDataProximaDose() != null
                && registroSaude.getDataProximaDose().isBefore(registroSaude.getDataRealizacao()))
            throw new IllegalArgumentException("Data da proxima dose nao pode ser anterior a data de realizacao.");
        buscarRelacionamentos(registroSaude);
        return registroSaudeRepository.save(registroSaude);
    }

    @Override
    @Transactional
    public RegistroSaude update(RegistroSaude registroSaude) {
        if (registroSaude == null)
            throw new IllegalArgumentException("RegistroSaude nao pode ser nulo.");
        if (registroSaude.getId() == null)
            throw new IllegalArgumentException("ID e obrigatorio para atualizacao.");
        if (!registroSaudeRepository.existsById(registroSaude.getId()))
            throw new RecursoNaoEncontradoException("RegistroSaude nao encontrado com id: " + registroSaude.getId());
        if (registroSaude.getAnimal() == null)
            throw new IllegalArgumentException("Animal e obrigatorio.");
        if (registroSaude.getTipo() == null)
            throw new IllegalArgumentException("Tipo de procedimento e obrigatorio.");
        if (registroSaude.getDataRealizacao() == null)
            throw new IllegalArgumentException("Data de realizacao e obrigatoria.");
        if (registroSaude.getDataProximaDose() != null
                && registroSaude.getDataProximaDose().isBefore(registroSaude.getDataRealizacao()))
            throw new IllegalArgumentException("Data da proxima dose nao pode ser anterior a data de realizacao.");
        buscarRelacionamentos(registroSaude);
        return registroSaudeRepository.save(registroSaude);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        if (!registroSaudeRepository.existsById(id))
            throw new RecursoNaoEncontradoException("RegistroSaude nao encontrado com id: " + id);
        registroSaudeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistroSaude> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return registroSaudeRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistroSaude findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return registroSaudeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("RegistroSaude nao encontrado com id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroSaude> findByAnimalId(Long animalId) {
        if (animalId == null)
            throw new IllegalArgumentException("ID do animal nao pode ser nulo.");
        return registroSaudeRepository.findByAnimalId(animalId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroSaude> findByTipo(TipoProcedimentoEnum tipo) {
        if (tipo == null)
            throw new IllegalArgumentException("Tipo nao pode ser nulo.");
        return registroSaudeRepository.findByTipo(tipo);
    }

    // Animal e responsável chegam só com o id; aqui buscamos os registros completos no banco
    private void buscarRelacionamentos(RegistroSaude registroSaude) {
        Long animalId = registroSaude.getAnimal().getId();
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal nao encontrado com id: " + animalId));
        registroSaude.setAnimal(animal);

        if (registroSaude.getResponsavel() != null && registroSaude.getResponsavel().getId() != null) {
            Long pessoaId = registroSaude.getResponsavel().getId();
            Pessoa responsavel = pessoaRepository.findById(pessoaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Responsavel nao encontrado com id: " + pessoaId));
            registroSaude.setResponsavel(responsavel);
        }
    }
}
