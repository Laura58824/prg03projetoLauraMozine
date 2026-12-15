package br.com.ifba.gestaoanimal.logauditoria.controller;

import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.dto.LogAuditoriaResponseDTO;
import br.com.ifba.gestaoanimal.logauditoria.entity.LogAuditoria;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Logs são somente leitura: são gravados automaticamente pelos outros controllers,
// por isso não existe POST, PUT nem DELETE aqui.
@RestController
@RequestMapping("/api/logs-auditoria")
@PreAuthorize("hasAuthority('VISUALIZAR_LOG_AUDITORIA')")
public class LogAuditoriaController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "dataHora", "acao");

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    // GET ?page=0&size=10&sort=dataHora,desc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<LogAuditoriaResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "dataHora", direction = Sort.Direction.DESC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<LogAuditoriaResponseDTO> pagina = logAuditoriaService.findAll(pageable).map(LogAuditoriaResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LogAuditoriaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(LogAuditoriaResponseDTO.fromEntity(logAuditoriaService.findById(id)));
    }

    // GET /api/logs-auditoria/usuario/1
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<LogAuditoriaResponseDTO>> findByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(converter(logAuditoriaService.findByUsuario(usuarioId)));
    }

    // GET /api/logs-auditoria/buscar?acao=animal
    @GetMapping("/buscar")
    public ResponseEntity<List<LogAuditoriaResponseDTO>> findByAcao(@RequestParam String acao) {
        return ResponseEntity.ok(converter(logAuditoriaService.findByAcao(acao)));
    }

    // GET /api/logs-auditoria/periodo?inicio=2026-12-01T00:00:00&fim=2026-12-31T23:59:59
    @GetMapping("/periodo")
    public ResponseEntity<List<LogAuditoriaResponseDTO>> findByPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(converter(logAuditoriaService.findByPeriodo(inicio, fim)));
    }

    private List<LogAuditoriaResponseDTO> converter(List<LogAuditoria> logs) {
        return logs.stream().map(LogAuditoriaResponseDTO::fromEntity).toList();
    }
}
