package br.com.ifba.gestaoanimal.necessidade.controller;

import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.necessidade.dto.NecessidadeRequestDTO;
import br.com.ifba.gestaoanimal.necessidade.dto.NecessidadeResponseDTO;
import br.com.ifba.gestaoanimal.necessidade.entity.Necessidade;
import br.com.ifba.gestaoanimal.necessidade.service.NecessidadeIService;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import jakarta.validation.Valid;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Necessidades da organização (o que está faltando para doar).
// Quem tem VISUALIZAR_NECESSIDADE (pessoa comum) só lê; quem tem GERENCIAR_NECESSIDADE (admin) cadastra, edita e exclui.
@RestController
@RequestMapping("/api/necessidades")
public class NecessidadeController {

    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "titulo", "tipo", "urgente");

    @Autowired
    private NecessidadeIService necessidadeService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('GERENCIAR_NECESSIDADE')")
    public ResponseEntity<NecessidadeResponseDTO> save(@Valid @RequestBody NecessidadeRequestDTO dto) {
        Necessidade salvo = necessidadeService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Cadastrou necessidade (ID " + salvo.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(NecessidadeResponseDTO.fromEntity(salvo));
    }

    // GET ?page=0&size=10 (página começa em 0; no máximo 50 por página)
    @GetMapping
    @PreAuthorize("hasAnyAuthority('VISUALIZAR_NECESSIDADE', 'GERENCIAR_NECESSIDADE')")
    public ResponseEntity<PaginaResponseDTO<NecessidadeResponseDTO>> findAll(
            @SortDefault.SortDefaults({
                    @SortDefault(sort = "urgente", direction = Sort.Direction.DESC),
                    @SortDefault(sort = "titulo", direction = Sort.Direction.ASC)}) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<NecessidadeResponseDTO> pagina = necessidadeService.findAll(pageable).map(NecessidadeResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('VISUALIZAR_NECESSIDADE', 'GERENCIAR_NECESSIDADE')")
    public ResponseEntity<NecessidadeResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(NecessidadeResponseDTO.fromEntity(necessidadeService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GERENCIAR_NECESSIDADE')")
    public ResponseEntity<NecessidadeResponseDTO> update(@PathVariable Long id, @Valid @RequestBody NecessidadeRequestDTO dto) {
        Necessidade entidade = dto.toEntity();
        entidade.setId(id);
        Necessidade atualizado = necessidadeService.update(entidade);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Editou necessidade (ID " + id + ")");
        return ResponseEntity.ok(NecessidadeResponseDTO.fromEntity(atualizado));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('GERENCIAR_NECESSIDADE')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        necessidadeService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Excluiu necessidade (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }
}
