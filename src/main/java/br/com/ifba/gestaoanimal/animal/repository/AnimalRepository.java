package br.com.ifba.gestaoanimal.animal.repository;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.PorteEnum;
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

    // Animais disponíveis para adoção (tela da pessoa comum), com filtros de espécie e porte
    Page<Animal> findByStatusAndAtivoTrue(StatusAnimalEnum status, Pageable pageable);

    Page<Animal> findByStatusAndEspecieAndAtivoTrue(StatusAnimalEnum status, EspecieEnum especie, Pageable pageable);

    Page<Animal> findByStatusAndPorteAndAtivoTrue(StatusAnimalEnum status, PorteEnum porte, Pageable pageable);

    Page<Animal> findByStatusAndEspecieAndPorteAndAtivoTrue(StatusAnimalEnum status, EspecieEnum especie, PorteEnum porte, Pageable pageable);

}