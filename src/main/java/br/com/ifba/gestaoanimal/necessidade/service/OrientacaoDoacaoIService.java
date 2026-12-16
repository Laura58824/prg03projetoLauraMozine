package br.com.ifba.gestaoanimal.necessidade.service;

import br.com.ifba.gestaoanimal.necessidade.entity.OrientacaoDoacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrientacaoDoacaoIService {

    OrientacaoDoacao save(OrientacaoDoacao orientacao);

    OrientacaoDoacao update(OrientacaoDoacao orientacao);

    void delete(Long id);

    Page<OrientacaoDoacao> findAll(Pageable pageable);

    OrientacaoDoacao findById(Long id);
}
