package br.com.ifba.gestaoanimal.doacao.controller;

import br.com.ifba.gestaoanimal.doacao.dto.DoacaoRequestDTO;
import br.com.ifba.gestaoanimal.doacao.dto.DoacaoResponseDTO;
import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.doacao.service.DoacaoIService;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Todas as operações de doação exigem a permissão GERENCIAR_DOACAO (voluntário não tem)
@RestController
@RequestMapping("/api/doacoes")
@PreAuthorize("hasAuthority('GERENCIAR_DOACAO')")
public class DoacaoController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "data", "tipo", "valor");

    @Autowired
    private DoacaoIService doacaoService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    public ResponseEntity<DoacaoResponseDTO> save(@Valid @RequestBody DoacaoRequestDTO dto) {
        Doacao salva = doacaoService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Registrou doação (ID " + salva.getId() + ") - tipo: " + salva.getTipo());
        return ResponseEntity.status(HttpStatus.CREATED).body(DoacaoResponseDTO.fromEntity(salva));
    }

    // GET ?page=0&size=10&sort=data,desc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<DoacaoResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "data", direction = Sort.Direction.DESC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<DoacaoResponseDTO> pagina = doacaoService.findAll(pageable).map(DoacaoResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoacaoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(DoacaoResponseDTO.fromEntity(doacaoService.findById(id)));
    }

    // GET /api/doacoes/doador/5
    @GetMapping("/doador/{doadorId}")
    public ResponseEntity<List<DoacaoResponseDTO>> findByDoador(@PathVariable Long doadorId) {
        return ResponseEntity.ok(converter(doacaoService.findByDoador(doadorId)));
    }

    // GET /api/doacoes/tipo/FINANCEIRA
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<DoacaoResponseDTO>> findByTipo(@PathVariable TipoDoacaoEnum tipo) {
        return ResponseEntity.ok(converter(doacaoService.findByTipo(tipo)));
    }

    // GET /api/doacoes/periodo?inicio=2026-01-01&fim=2026-12-31
    @GetMapping("/periodo")
    public ResponseEntity<List<DoacaoResponseDTO>> findByPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(converter(doacaoService.findByPeriodo(inicio, fim)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DoacaoResponseDTO> update(@PathVariable Long id, @Valid @RequestBody DoacaoRequestDTO dto) {
        Doacao doacao = dto.toEntity();
        doacao.setId(id);
        Doacao atualizada = doacaoService.update(doacao);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou doação (ID " + atualizada.getId() + ")");
        return ResponseEntity.ok(DoacaoResponseDTO.fromEntity(atualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        doacaoService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Excluiu doação (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }

    private List<DoacaoResponseDTO> converter(List<Doacao> doacoes) {
        return doacoes.stream().map(DoacaoResponseDTO::fromEntity).toList();
    }
}
