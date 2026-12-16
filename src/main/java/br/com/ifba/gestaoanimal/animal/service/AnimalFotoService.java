package br.com.ifba.gestaoanimal.animal.service;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.entity.AnimalFoto;
import br.com.ifba.gestaoanimal.animal.repository.AnimalFotoRepository;
import br.com.ifba.gestaoanimal.animal.repository.AnimalRepository;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import java.io.IOException;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// Salva, devolve e remove a foto de um animal
@Service
public class AnimalFotoService {

    // Só aceita estes formatos de imagem
    private static final Set<String> TIPOS_ACEITOS = Set.of("image/jpeg", "image/png", "image/webp");

    // 2 MB (o limite do Spring no application.properties também é 2 MB)
    private static final long TAMANHO_MAXIMO = 2 * 1024 * 1024;

    @Autowired
    private AnimalFotoRepository fotoRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Transactional
    public void salvar(Long animalId, MultipartFile arquivo) {
        Animal animal = buscarAnimal(animalId);
        if (arquivo == null || arquivo.isEmpty())
            throw new IllegalArgumentException("Escolha uma imagem.");
        if (!TIPOS_ACEITOS.contains(arquivo.getContentType()))
            throw new IllegalArgumentException("A foto deve ser JPG, PNG ou WEBP.");
        if (arquivo.getSize() > TAMANHO_MAXIMO)
            throw new IllegalArgumentException("A foto deve ter no máximo 2 MB.");

        AnimalFoto foto = fotoRepository.findById(animalId).orElseGet(AnimalFoto::new);
        foto.setAnimalId(animalId);
        try {
            foto.setDados(arquivo.getBytes());
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível ler a imagem enviada.");
        }
        foto.setTipo(arquivo.getContentType());
        fotoRepository.save(foto);

        // marca no animal que ele tem foto (usado no "temFoto" da resposta)
        animal.setFotoTipo(arquivo.getContentType());
        animalRepository.save(animal);
    }

    @Transactional(readOnly = true)
    public AnimalFoto buscar(Long animalId) {
        return fotoRepository.findById(animalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Este animal não tem foto."));
    }

    @Transactional
    public void remover(Long animalId) {
        Animal animal = buscarAnimal(animalId);
        if (fotoRepository.existsById(animalId))
            fotoRepository.deleteById(animalId);
        animal.setFotoTipo(null);
        animalRepository.save(animal);
    }

    private Animal buscarAnimal(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID não pode ser nulo.");
        return animalRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Animal não encontrado com id: " + id));
    }
}
