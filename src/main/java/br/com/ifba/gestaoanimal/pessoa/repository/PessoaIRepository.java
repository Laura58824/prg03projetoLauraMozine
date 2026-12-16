package br.com.ifba.gestaoanimal.pessoa.repository;

import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PessoaIRepository extends JpaRepository<Pessoa, Long> {
    List<Pessoa> findByAtivoTrue();

    // Versão paginada: só os registros ativos, com LIMIT/OFFSET feito no banco
    Page<Pessoa> findByAtivoTrue(Pageable pageable);
    
    List<Pessoa> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome);
    
    List<Pessoa> findByNomeContainingIgnoreCase(String nome);
    
    boolean existsByCpf(String cpf);

    // O e-mail serve para entrar no sistema, então não pode repetir
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}