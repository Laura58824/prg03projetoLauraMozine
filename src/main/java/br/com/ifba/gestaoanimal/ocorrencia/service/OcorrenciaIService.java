package br.com.ifba.gestaoanimal.ocorrencia.service;

import br.com.ifba.gestaoanimal.enums.StatusOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.TipoOcorrenciaEnum;
import br.com.ifba.gestaoanimal.ocorrencia.entity.Ocorrencia;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OcorrenciaIService {
    
    Ocorrencia save(Ocorrencia ocorrencia);
    Ocorrencia update(Ocorrencia ocorrencia);
    void delete(Long id);
    Page<Ocorrencia> findAll(Pageable pageable);
    Ocorrencia findById(Long id);
    List<Ocorrencia> findByStatus(StatusOcorrenciaEnum status);
    List<Ocorrencia> findByTipo(TipoOcorrenciaEnum tipo);
    Ocorrencia registrarAtendimento(Long id, Pessoa voluntario);
    Ocorrencia atualizarOcorrenciaAtribuida(Ocorrencia dados, Long pessoaId);
    List<Ocorrencia> findByVoluntario(Long pessoaId);
    List<Ocorrencia> findByRegistradaPor(Long pessoaId);
    
}