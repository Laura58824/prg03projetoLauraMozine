package br.com.ifba.gestaoanimal.animal.service;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.repository.AnimalRepository;
import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.PorteEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.ocorrencia.entity.Ocorrencia;
import br.com.ifba.gestaoanimal.ocorrencia.repository.OcorrenciaIRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnimalService implements AnimalIService {

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private OcorrenciaIRepository ocorrenciaRepository;

    @Override
    @Transactional
    public Animal save(Animal animal) {
        if (animal == null)
            throw new IllegalArgumentException("Animal não pode ser nulo.");
        if (animal.getId() != null)
            throw new IllegalArgumentException("Animal novo não deve ter ID.");

        animal.setAtivo(true);
        animal.setOcorrencia(buscarOcorrencia(animal.getOcorrencia()));

        return animalRepository.save(animal);
    }

    @Override
    @Transactional
    public Animal update(Animal animal) {
        if (animal == null)
            throw new IllegalArgumentException("Animal não pode ser nulo.");
        if (animal.getId() == null)
            throw new IllegalArgumentException("ID é obrigatório para atualização.");
        Animal original = animalRepository.findById(animal.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal não encontrado com id: " + animal.getId()));

        // Copia os campos editáveis para o registro original (o campo "ativo" é mantido)
        original.setNome(animal.getNome());
        original.setEspecie(animal.getEspecie());
        original.setRaca(animal.getRaca());
        original.setSexo(animal.getSexo());
        original.setIdadeEstimada(animal.getIdadeEstimada());
        original.setPorte(animal.getPorte());
        original.setTemperamento(animal.getTemperamento());
        original.setNecessidadesEspeciais(animal.getNecessidadesEspeciais());
        original.setStatus(animal.getStatus());
        original.setDataEntrada(animal.getDataEntrada());
        original.setOcorrencia(buscarOcorrencia(animal.getOcorrencia()));

        return animalRepository.save(original);
    }

    // Exclusão lógica: o animal não é apagado do banco, só fica com ativo = false
    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID não pode ser nulo.");

        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal não encontrado com id: " + id));

        if (Boolean.FALSE.equals(animal.getAtivo()))
            throw new IllegalStateException("Animal já está inativo.");

        animal.setAtivo(false);
        animalRepository.save(animal);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Animal> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return animalRepository.findByAtivoTrue(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Animal findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID não pode ser nulo.");

        return animalRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal não encontrado com id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Animal> findByNome(String nome) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome para busca não pode ser vazio.");

        return animalRepository.findByNomeContainingIgnoreCase(nome);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Animal> findByStatus(StatusAnimalEnum status) {
        if (status == null)
            throw new IllegalArgumentException("Status não pode ser nulo.");

        return animalRepository.findByStatusAndAtivoTrue(status);
    }

    // A ocorrência chega só com o id; aqui buscamos a ocorrência completa no banco
    private Ocorrencia buscarOcorrencia(Ocorrencia ocorrencia) {
        if (ocorrencia == null || ocorrencia.getId() == null)
            return null;
        return ocorrenciaRepository.findById(ocorrencia.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrencia nao encontrada com id: " + ocorrencia.getId()));
    }


    // Só animais ativos e com status DISPONIVEL (a pessoa comum não vê os outros)
    @Override
    @Transactional(readOnly = true)
    public Page<Animal> findDisponiveis(EspecieEnum especie, PorteEnum porte, Pageable pageable) {
        StatusAnimalEnum disponivel = StatusAnimalEnum.DISPONIVEL;
        if (especie != null && porte != null)
            return animalRepository.findByStatusAndEspecieAndPorteAndAtivoTrue(disponivel, especie, porte, pageable);
        if (especie != null)
            return animalRepository.findByStatusAndEspecieAndAtivoTrue(disponivel, especie, pageable);
        if (porte != null)
            return animalRepository.findByStatusAndPorteAndAtivoTrue(disponivel, porte, pageable);
        return animalRepository.findByStatusAndAtivoTrue(disponivel, pageable);
    }
}
