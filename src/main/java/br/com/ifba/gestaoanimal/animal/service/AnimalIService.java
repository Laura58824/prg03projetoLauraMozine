
package br.com.ifba.gestaoanimal.animal.service;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.PorteEnum;
import br.com.ifba.gestaoanimal.enums.SexoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AnimalIService {

    Animal save(Animal animal);

    Animal update(Animal animal);

    void delete(Long id);

    Page<Animal> findAll(Pageable pageable);

    Animal findById(Long id);

    List<Animal> findByNome(String nome);

    List<Animal> findByStatus(StatusAnimalEnum status);

    Page<Animal> findDisponiveis(EspecieEnum especie, PorteEnum porte, SexoEnum sexo, Pageable pageable);

}

