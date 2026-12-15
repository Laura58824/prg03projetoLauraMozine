package br.com.ifba.gestaoanimal.doacao.repository;

import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DoacaoRepository extends JpaRepository<Doacao, Long> {

    List<Doacao> findByDoadorId(Long doadorId);

    List<Doacao> findByTipo(TipoDoacaoEnum tipo);

    List<Doacao> findByDataBetween(LocalDate inicio, LocalDate fim);

    List<Doacao> findAllByOrderByDataDesc();

    // Soma dos valores de um tipo de doação (usado no dashboard para o total arrecadado em dinheiro)
    @Query("select coalesce(sum(d.valor), 0) from Doacao d where d.tipo = :tipo")
    BigDecimal somarValorPorTipo(@Param("tipo") TipoDoacaoEnum tipo);
}