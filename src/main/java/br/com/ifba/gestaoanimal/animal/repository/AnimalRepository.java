package br.com.ifba.gestaoanimal.animal.repository;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {

    List<Animal> findByAtivoTrue();

    // Versão paginada: só os registros ativos, com LIMIT/OFFSET feito no banco
    Page<Animal> findByAtivoTrue(Pageable pageable);

    List<Animal> findByStatus(StatusAnimalEnum status);

    List<Animal> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome);

    List<Animal> findByStatusAndAtivoTrue(StatusAnimalEnum status);

    // Contagens usadas no dashboard (o banco faz o COUNT, sem trazer os registros)
    long countByAtivoTrue();

    long countByStatusAndAtivoTrue(StatusAnimalEnum status);

    public List<Animal> findByNomeContainingIgnoreCase(String nome);


}