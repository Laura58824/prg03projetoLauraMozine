package br.com.ifba.gestaoanimal.solicitacaovoluntario.service;

import br.com.ifba.gestaoanimal.enums.StatusSolicitacaoEnum;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.entity.SolicitacaoVoluntario;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SolicitacaoVoluntarioIService {
    SolicitacaoVoluntario save(SolicitacaoVoluntario solicitacao);
    SolicitacaoVoluntario update(SolicitacaoVoluntario solicitacao);
    Page<SolicitacaoVoluntario> findAll(Pageable pageable);
    List<SolicitacaoVoluntario> findByStatus(StatusSolicitacaoEnum status);
    SolicitacaoVoluntario findById(Long id);

    List<SolicitacaoVoluntario> findBySolicitante(Long pessoaId);
    SolicitacaoVoluntario aprovar(Long id, Pessoa analisadoPor, String observacaoAdmin);
    SolicitacaoVoluntario recusar(Long id, Pessoa analisadoPor, String observacaoAdmin);
}