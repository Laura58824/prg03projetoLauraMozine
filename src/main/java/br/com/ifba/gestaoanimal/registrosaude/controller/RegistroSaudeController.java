package br.com.ifba.gestaoanimal.registrosaude.controller;

import br.com.ifba.gestaoanimal.enums.TipoProcedimentoEnum;
import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.registrosaude.dto.RegistroSaudeRequestDTO;
import br.com.ifba.gestaoanimal.registrosaude.dto.RegistroSaudeResponseDTO;
import br.com.ifba.gestaoanimal.registrosaude.entity.RegistroSaude;
import br.com.ifba.gestaoanimal.registrosaude.service.RegistroSaudeIService;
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
@RequestMapping("/api/registros-saude")
public class RegistroSaudeController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "dataRealizacao", "dataProximaDose", "tipo");

    @Autowired
    private RegistroSaudeIService registroSaudeService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('CADASTRAR_REGISTRO_SAUDE')")
    public ResponseEntity<RegistroSaudeResponseDTO> save(@Valid @RequestBody RegistroSaudeRequestDTO dto) {
        RegistroSaude salvo = registroSaudeService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Cadastrou registro de saúde (ID " + salvo.getId() + ") - tipo: " + salvo.getTipo());
        return ResponseEntity.status(HttpStatus.CREATED).body(RegistroSaudeResponseDTO.fromEntity(salvo));
    }

    // GET ?page=0&size=10&sort=dataRealizacao,desc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    @PreAuthorize("hasAuthority('VISUALIZAR_REGISTRO_SAUDE')")
    public ResponseEntity<PaginaResponseDTO<RegistroSaudeResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "dataRealizacao", direction = Sort.Direction.DESC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<RegistroSaudeResponseDTO> pagina = registroSaudeService.findAll(pageable).map(RegistroSaudeResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VISUALIZAR_REGISTRO_SAUDE')")
    public ResponseEntity<RegistroSaudeResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(RegistroSaudeResponseDTO.fromEntity(registroSaudeService.findById(id)));
    }

    // GET /api/registros-saude/animal/4 -> histórico de saúde de um animal
    @GetMapping("/animal/{animalId}")
    @PreAuthorize("hasAuthority('VISUALIZAR_REGISTRO_SAUDE')")
    public ResponseEntity<List<RegistroSaudeResponseDTO>> findByAnimal(@PathVariable Long animalId) {
        return ResponseEntity.ok(converter(registroSaudeService.findByAnimalId(animalId)));
    }

    // GET /api/registros-saude/tipo/VACINA
    @GetMapping("/tipo/{tipo}")
    @PreAuthorize("hasAuthority('VISUALIZAR_REGISTRO_SAUDE')")
    public ResponseEntity<List<RegistroSaudeResponseDTO>> findByTipo(@PathVariable TipoProcedimentoEnum tipo) {
        return ResponseEntity.ok(converter(registroSaudeService.findByTipo(tipo)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EDITAR_REGISTRO_SAUDE')")
    public ResponseEntity<RegistroSaudeResponseDTO> update(@PathVariable Long id, @Valid @RequestBody RegistroSaudeRequestDTO dto) {
        RegistroSaude registro = dto.toEntity();
        registro.setId(id);
        RegistroSaude atualizado = registroSaudeService.update(registro);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou registro de saúde (ID " + atualizado.getId() + ")");
        return ResponseEntity.ok(RegistroSaudeResponseDTO.fromEntity(atualizado));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DESATIVAR_REGISTRO_SAUDE')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        registroSaudeService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Excluiu registro de saúde (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }

    private List<RegistroSaudeResponseDTO> converter(List<RegistroSaude> registros) {
        return registros.stream().map(RegistroSaudeResponseDTO::fromEntity).toList();
    }
}
