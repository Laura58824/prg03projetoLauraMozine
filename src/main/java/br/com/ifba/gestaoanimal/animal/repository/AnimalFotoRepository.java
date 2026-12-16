package br.com.ifba.gestaoanimal.animal.repository;

import br.com.ifba.gestaoanimal.animal.entity.AnimalFoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnimalFotoRepository extends JpaRepository<AnimalFoto, Long> {
}
