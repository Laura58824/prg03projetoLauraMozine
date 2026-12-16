package br.com.ifba.gestaoanimal.necessidade.entity;

import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import lombok.*;

// Algo que a organização está precisando receber (ex.: "Ração para filhotes").
// Quando a necessidade for atendida, o admin exclui.
@Entity
@Table(name = "necessidade")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class Necessidade extends PersistenceEntity {

    @Column(name = "titulo", nullable = false, length = 100)
    private String titulo;

    @Column(name = "descricao", length = 500)
    private String descricao;

    // Reaproveita os tipos de doação: FINANCEIRA, MATERIAL, ALIMENTO, MEDICAMENTO
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoDoacaoEnum tipo;

    @Column(name = "urgente", nullable = false)
    private Boolean urgente = false;
}
