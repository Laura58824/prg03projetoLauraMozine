package br.com.ifba.gestaoanimal.animal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// Foto do animal, numa tabela separada.
// Assim a listagem de animais não carrega as imagens (que são grandes) sem precisar.
@Entity
@Table(name = "animal_foto")
@Getter
@Setter
public class AnimalFoto {

    // O id é o mesmo do animal: cada animal tem no máximo uma foto
    @Id
    @Column(name = "animal_id")
    private Long animalId;

    // bytes da imagem (no PostgreSQL vira uma coluna bytea)
    @Column(name = "dados", nullable = false)
    private byte[] dados;

    // tipo da imagem: image/jpeg, image/png ou image/webp
    @Column(name = "tipo", nullable = false, length = 30)
    private String tipo;
}
