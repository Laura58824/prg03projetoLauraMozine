package br.com.ifba.gestaoanimal.adocao.repository;

import br.com.ifba.gestaoanimal.adocao.entity.Adocao;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdocaoRepository extends JpaRepository<Adocao, Long> {
    
    List<Adocao> findByStatus(StatusAdocaoEnum status);

    // Adoções pedidas por uma pessoa (tela "Minhas adoções")
    List<Adocao> findByAdotanteIdOrderByDataAberturaDesc(Long adotanteId);

    // Confere se a pessoa já tem um pedido em andamento para o mesmo animal
    // Pedidos ainda em andamento de um animal (para recusar quando ele for adotado)
    List<Adocao> findByAnimalIdAndStatusIn(Long animalId, List<StatusAdocaoEnum> status);

    boolean existsByAdotanteIdAndAnimalIdAndStatusIn(Long adotanteId, Long animalId, List<StatusAdocaoEnum> status);

    // Contagem usada no dashboard
    long countByStatus(StatusAdocaoEnum status);
    
}