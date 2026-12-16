package br.com.ifba.gestaoanimal.necessidade.controller;

import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.necessidade.dto.OrientacaoDoacaoRequestDTO;
import br.com.ifba.gestaoanimal.necessidade.dto.OrientacaoDoacaoResponseDTO;
import br.com.ifba.gestaoanimal.necessidade.entity.OrientacaoDoacao;
import br.com.ifba.gestaoanimal.necessidade.service.OrientacaoDoacaoIService;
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

// Orientações de como doar (Pix, onde entregar, horários...).
// Quem tem VISUALIZAR_NECESSIDADE (pessoa comum) só lê; quem tem GERENCIAR_NECESSIDADE (admin) cadastra, edita e exclui.
@RestController
@RequestMapping("/api/orientacoes-doacao")
public class OrientacaoDoacaoController {

    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "titulo");

    @Autowired
    private OrientacaoDoacaoIService orientacaoService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('GERENCIAR_NECESSIDADE')")
    public ResponseEntity<OrientacaoDoacaoResponseDTO> save(@Valid @RequestBody OrientacaoDoacaoRequestDTO dto) {
        OrientacaoDoacao salvo = orientacaoService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Cadastrou orientação de doação (ID " + salvo.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(OrientacaoDoacaoResponseDTO.fromEntity(salvo));
    }

    // GET ?page=0&size=10 (página começa em 0; no máximo 50 por página)
    @GetMapping
    @PreAuthorize("hasAnyAuthority('VISUALIZAR_NECESSIDADE', 'GERENCIAR_NECESSIDADE')")
    public ResponseEntity<PaginaResponseDTO<OrientacaoDoacaoResponseDTO>> findAll(
            @SortDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<OrientacaoDoacaoResponseDTO> pagina = orientacaoService.findAll(pageable).map(OrientacaoDoacaoResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('VISUALIZAR_NECESSIDADE', 'GERENCIAR_NECESSIDADE')")
    public ResponseEntity<OrientacaoDoacaoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(OrientacaoDoacaoResponseDTO.fromEntity(orientacaoService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GERENCIAR_NECESSIDADE')")
    public ResponseEntity<OrientacaoDoacaoResponseDTO> update(@PathVariable Long id, @Valid @RequestBody OrientacaoDoacaoRequestDTO dto) {
        OrientacaoDoacao entidade = dto.toEntity();
        entidade.setId(id);
        OrientacaoDoacao atualizado = orientacaoService.update(entidade);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Editou orientação de doação (ID " + id + ")");
        return ResponseEntity.ok(OrientacaoDoacaoResponseDTO.fromEntity(atualizado));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('GERENCIAR_NECESSIDADE')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orientacaoService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Excluiu orientação de doação (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }
}
