package br.com.ifba.gestaoanimal.necessidade.repository;

import br.com.ifba.gestaoanimal.necessidade.entity.Necessidade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NecessidadeRepository extends JpaRepository<Necessidade, Long> {
}
