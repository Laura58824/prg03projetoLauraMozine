package br.com.ifba.gestaoanimal.pessoa.service;

import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface PessoaIService {
    
    Pessoa save(Pessoa pessoa);
    
    Pessoa update(Pessoa pessoa);
    
    void delete(Long id);
    
    Page<Pessoa> findAll(Pageable pageable);
    
    Pessoa findById(Long id);
    
    List<Pessoa> findByNome(String nome);
}