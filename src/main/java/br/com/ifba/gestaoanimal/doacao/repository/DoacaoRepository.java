package br.com.ifba.gestaoanimal.doacao.repository;

import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum;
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

    // Soma dos valores RECEBIDOS de um tipo de doação (dashboard: total arrecadado em dinheiro).
    // Doação sem status é das antigas, que já foram recebidas.
    @Query("select coalesce(sum(d.valor), 0) from Doacao d where d.tipo = :tipo "
            + "and (d.status is null or d.status = br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum.RECEBIDA)")
    BigDecimal somarValorPorTipo(@Param("tipo") TipoDoacaoEnum tipo);

    // Quantas doações já foram recebidas (as sem status são antigas e contam como recebidas)
    @Query("select count(d) from Doacao d where d.status is null "
            + "or d.status = br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum.RECEBIDA")
    long contarRecebidas();

    long countByStatus(StatusDoacaoEnum status);

    List<Doacao> findByStatus(StatusDoacaoEnum status);

    // Doações da pessoa logada, as mais recentes primeiro
    List<Doacao> findByDoadorIdOrderByDataDescIdDesc(Long doadorId);
}