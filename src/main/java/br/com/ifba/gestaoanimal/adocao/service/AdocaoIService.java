package br.com.ifba.gestaoanimal.adocao.service;

import br.com.ifba.gestaoanimal.adocao.entity.Adocao;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface AdocaoIService {
    Adocao save(Adocao adocao);
    
    Adocao update(Adocao adocao);
    
    void delete(Long id);
    
    Page<Adocao> findAll(Pageable pageable);
    
    Adocao findById(Long id);
    
    List<Adocao> findByStatus(StatusAdocaoEnum status);

    Adocao registrarInteresse(Long animalId, Pessoa adotante, String mensagem);

    List<Adocao> findByAdotante(Long adotanteId);
}