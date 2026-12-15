package br.com.ifba.gestaoanimal.registrosaude.service;

import br.com.ifba.gestaoanimal.enums.TipoProcedimentoEnum;
import br.com.ifba.gestaoanimal.registrosaude.entity.RegistroSaude;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RegistroSaudeIService {
    RegistroSaude save(RegistroSaude registroSaude);
    RegistroSaude update(RegistroSaude registroSaude);
    void delete(Long id);
    Page<RegistroSaude> findAll(Pageable pageable);
    RegistroSaude findById(Long id);
    List<RegistroSaude> findByAnimalId(Long animalId);
    List<RegistroSaude> findByTipo(TipoProcedimentoEnum tipo);
}