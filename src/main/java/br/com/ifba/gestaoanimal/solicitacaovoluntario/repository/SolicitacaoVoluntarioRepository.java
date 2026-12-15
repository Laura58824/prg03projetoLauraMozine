package br.com.ifba.gestaoanimal.solicitacaovoluntario.repository;

import br.com.ifba.gestaoanimal.enums.StatusSolicitacaoEnum;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.entity.SolicitacaoVoluntario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoVoluntarioRepository extends JpaRepository<SolicitacaoVoluntario, Long> {
    List<SolicitacaoVoluntario> findByStatus(StatusSolicitacaoEnum status);

    List<SolicitacaoVoluntario> findBySolicitanteId(Long pessoaId);

    // Contagem usada no dashboard
    long countByStatus(StatusSolicitacaoEnum status);
}