package br.com.ifba.gestaoanimal.animal.controller;

import br.com.ifba.gestaoanimal.animal.dto.AnimalRequestDTO;
import br.com.ifba.gestaoanimal.animal.dto.AnimalResponseDTO;
import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.service.AnimalIService;
import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.PorteEnum;
import br.com.ifba.gestaoanimal.enums.SexoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/animais")
public class AnimalController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "nome", "especie", "sexo", "porte", "idadeEstimada", "status", "dataEntrada");

    @Autowired
    private AnimalIService animalService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('CADASTRAR_ANIMAL')")
    public ResponseEntity<AnimalResponseDTO> save(@Valid @RequestBody AnimalRequestDTO dto) {
        Animal salvo = animalService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Cadastrou animal: " + salvo.getNome() + " (ID " + salvo.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(AnimalResponseDTO.fromEntity(salvo));
    }

    // GET ?page=0&size=10&sort=nome,asc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    @PreAuthorize("hasAuthority('VISUALIZAR_ANIMAL')")
    public ResponseEntity<PaginaResponseDTO<AnimalResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<AnimalResponseDTO> pagina = animalService.findAll(pageable).map(AnimalResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    // Animais disponíveis para adoção (usado pela pessoa comum)
    // GET /api/animais/disponiveis?especie=GATO&porte=PEQUENO&sexo=FEMEA&page=0&size=8
    @GetMapping("/disponiveis")
    @PreAuthorize("hasAnyAuthority('VISUALIZAR_ANIMAL_DISPONIVEL', 'VISUALIZAR_ANIMAL')")
    public ResponseEntity<PaginaResponseDTO<AnimalResponseDTO>> findDisponiveis(
            @RequestParam(required = false) EspecieEnum especie,
            @RequestParam(required = false) PorteEnum porte,
            @RequestParam(required = false) SexoEnum sexo,
            @PageableDefault(size = 8, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<AnimalResponseDTO> pagina = animalService.findDisponiveis(especie, porte, sexo, pageable).map(AnimalResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VISUALIZAR_ANIMAL')")
    public ResponseEntity<AnimalResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(AnimalResponseDTO.fromEntity(animalService.findById(id)));
    }

    // GET /api/animais/buscar?nome=thor
    @GetMapping("/buscar")
    @PreAuthorize("hasAuthority('VISUALIZAR_ANIMAL')")
    public ResponseEntity<List<AnimalResponseDTO>> findByNome(@RequestParam String nome) {
        return ResponseEntity.ok(animalService.findByNome(nome).stream()
                .map(AnimalResponseDTO::fromEntity)
                .toList());
    }

    // GET /api/animais/status/DISPONIVEL
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('VISUALIZAR_ANIMAL')")
    public ResponseEntity<List<AnimalResponseDTO>> findByStatus(@PathVariable StatusAnimalEnum status) {
        return ResponseEntity.ok(animalService.findByStatus(status).stream()
                .map(AnimalResponseDTO::fromEntity)
                .toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EDITAR_ANIMAL')")
    public ResponseEntity<AnimalResponseDTO> update(@PathVariable Long id, @Valid @RequestBody AnimalRequestDTO dto) {
        Animal animal = dto.toEntity();
        animal.setId(id);
        Animal atualizado = animalService.update(animal);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou animal: " + atualizado.getNome() + " (ID " + atualizado.getId() + ")");
        return ResponseEntity.ok(AnimalResponseDTO.fromEntity(atualizado));
    }

    // Exclusão lógica (o animal fica com ativo = false)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DESATIVAR_ANIMAL')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Animal animal = animalService.findById(id);
        animalService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Desativou animal: " + animal.getNome() + " (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }
}
