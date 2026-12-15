package br.com.ifba.gestaoanimal.adocao.service;

import br.com.ifba.gestaoanimal.adocao.entity.Adocao;
import br.com.ifba.gestaoanimal.adocao.repository.AdocaoRepository;
import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.repository.AnimalRepository;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testa as regras de negócio da adoção (sem banco: os repositories são mocks)
@ExtendWith(MockitoExtension.class)
class AdocaoServiceTest {

    @Mock
    private AdocaoRepository adocaoRepository;

    @Mock
    private AnimalRepository animalRepository;

    @Mock
    private PessoaIRepository pessoaRepository;

    @InjectMocks
    private AdocaoService adocaoService;

    private Pessoa pessoa(Long id) {
        Pessoa pessoa = new Pessoa();
        pessoa.setId(id);
        return pessoa;
    }

    private Animal animal(StatusAnimalEnum status) {
        Animal animal = new Animal();
        animal.setId(1L);
        animal.setStatus(status);
        return animal;
    }

    @Test
    void concluirAdocaoMarcaOAnimalComoAdotado() {
        Animal animal = animal(StatusAnimalEnum.DISPONIVEL);
        Adocao original = new Adocao();
        original.setId(10L);
        original.setAnimal(animal);
        original.setDataAbertura(LocalDate.now());

        Adocao dados = new Adocao();
        dados.setId(10L);
        dados.setStatus(StatusAdocaoEnum.CONCLUIDA);
        dados.setAdotante(pessoa(2L));
        dados.setResponsavel(pessoa(3L));

        when(adocaoRepository.findById(10L)).thenReturn(Optional.of(original));
        when(pessoaRepository.findById(2L)).thenReturn(Optional.of(pessoa(2L)));
        when(pessoaRepository.findById(3L)).thenReturn(Optional.of(pessoa(3L)));
        when(adocaoRepository.save(any(Adocao.class))).thenAnswer(inv -> inv.getArgument(0));

        adocaoService.update(dados);

        // as duas alterações fazem parte da mesma transação (@Transactional no update)
        assertEquals(StatusAnimalEnum.ADOTADO, animal.getStatus());
        verify(animalRepository).save(animal);
        verify(adocaoRepository).save(dados);
    }

    @Test
    void naoPermiteAbrirAdocaoDeAnimalJaAdotado() {
        Adocao nova = new Adocao();
        Animal referencia = new Animal();
        referencia.setId(1L);
        nova.setAnimal(referencia);
        nova.setAdotante(pessoa(2L));
        nova.setResponsavel(pessoa(3L));

        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal(StatusAnimalEnum.ADOTADO)));

        assertThrows(IllegalStateException.class, () -> adocaoService.save(nova));
        verify(adocaoRepository, never()).save(any(Adocao.class));
    }
}
