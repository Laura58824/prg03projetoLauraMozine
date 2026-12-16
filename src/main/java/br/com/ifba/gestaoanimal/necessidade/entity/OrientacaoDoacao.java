package br.com.ifba.gestaoanimal.necessidade.entity;

import br.com.ifba.gestaoanimal.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import lombok.*;

// Orientação de como doar (ex.: "Pix", "Onde entregar ração", "Horário de atendimento")
@Entity
@Table(name = "orientacao_doacao")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OrientacaoDoacao extends PersistenceEntity {

    @Column(name = "titulo", nullable = false, length = 100)
    private String titulo;

    @Column(name = "texto", nullable = false, length = 1000)
    private String texto;
}
