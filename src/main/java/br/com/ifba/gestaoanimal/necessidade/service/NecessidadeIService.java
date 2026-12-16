package br.com.ifba.gestaoanimal.necessidade.service;

import br.com.ifba.gestaoanimal.necessidade.entity.Necessidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NecessidadeIService {

    Necessidade save(Necessidade necessidade);

    Necessidade update(Necessidade necessidade);

    void delete(Long id);

    Page<Necessidade> findAll(Pageable pageable);

    Necessidade findById(Long id);
}
