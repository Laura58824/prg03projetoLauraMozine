package br.com.ifba.gestaoanimal.doacao.service;

import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DoacaoIService {

    Doacao save(Doacao doacao);

    Doacao update(Doacao doacao);

    void delete(Long id);

    Doacao findById(Long id);

    Page<Doacao> findAll(Pageable pageable);

    List<Doacao> findByDoador(Long doadorId);

    List<Doacao> findByTipo(TipoDoacaoEnum tipo);

    List<Doacao> findByPeriodo(LocalDate inicio, LocalDate fim);

    List<Doacao> findByStatus(StatusDoacaoEnum status);

    List<Doacao> findMinhas(Long pessoaId);

    Doacao confirmarRecebimento(Long id);
}