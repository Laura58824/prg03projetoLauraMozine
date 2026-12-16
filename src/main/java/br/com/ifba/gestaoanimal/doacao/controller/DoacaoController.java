package br.com.ifba.gestaoanimal.doacao.controller;

import br.com.ifba.gestaoanimal.doacao.dto.DoacaoRequestDTO;
import br.com.ifba.gestaoanimal.doacao.dto.MinhaDoacaoRequestDTO;
import br.com.ifba.gestaoanimal.doacao.dto.DoacaoResponseDTO;
import br.com.ifba.gestaoanimal.doacao.entity.Doacao;
import br.com.ifba.gestaoanimal.doacao.service.DoacaoIService;
import br.com.ifba.gestaoanimal.enums.StatusDoacaoEnum;
import br.com.ifba.gestaoanimal.enums.TipoDoacaoEnum;
import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.necessidade.service.NecessidadeIService;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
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

    @Autowired
    private NecessidadeIService necessidadeService;

    // ---------- Pessoa comum ----------
    // As permissões destes dois métodos substituem a da classe (GERENCIAR_DOACAO).

    // "Quero doar": a pessoa avisa o que vai doar. Fica AGUARDANDO até a equipe confirmar o recebimento.
    @PostMapping("/minhas")
    @PreAuthorize("hasAuthority('REALIZAR_DOACAO')")
    public ResponseEntity<DoacaoResponseDTO> doar(@Valid @RequestBody MinhaDoacaoRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        Doacao doacao = new Doacao();
        doacao.setTipo(dto.getTipo());
        doacao.setDescricao(dto.getDescricao());
        doacao.setValor(dto.getValor());
        doacao.setQuantidade(dto.getQuantidade());
        doacao.setUnidade(dto.getUnidade());
        doacao.setData(LocalDate.now());
        doacao.setDoador(usuario.getPessoa());
        doacao.setStatus(StatusDoacaoEnum.AGUARDANDO);
        if (dto.getNecessidadeId() != null)
            doacao.setNecessidadeTitulo(necessidadeService.findById(dto.getNecessidadeId()).getTitulo());
        Doacao salva = doacaoService.save(doacao); // mesmas regras: valor para dinheiro, quantidade e unidade para o resto
        logAuditoriaService.registrar(usuario, "Avisou uma doação pelo site (ID " + salva.getId() + ") - tipo: " + salva.getTipo());
        return ResponseEntity.status(HttpStatus.CREATED).body(DoacaoResponseDTO.fromEntity(salva));
    }

    // Doações da pessoa logada
    @GetMapping("/minhas")
    @PreAuthorize("hasAuthority('REALIZAR_DOACAO')")
    public ResponseEntity<List<DoacaoResponseDTO>> minhas() {
        Long pessoaId = sessaoUsuario.getUsuarioLogado().getPessoa().getId();
        return ResponseEntity.ok(converter(doacaoService.findMinhas(pessoaId)));
    }

    // ---------- Equipe ----------

    // GET /api/doacoes/status/AGUARDANDO
    @GetMapping("/status/{status}")
    public ResponseEntity<List<DoacaoResponseDTO>> findByStatus(@PathVariable StatusDoacaoEnum status) {
        return ResponseEntity.ok(converter(doacaoService.findByStatus(status)));
    }

    // A equipe recebeu a doação avisada pelo site
    @PostMapping("/{id}/confirmar")
    public ResponseEntity<DoacaoResponseDTO> confirmar(@PathVariable Long id) {
        Doacao doacao = doacaoService.confirmarRecebimento(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Confirmou o recebimento da doação (ID " + id + ")");
        return ResponseEntity.ok(DoacaoResponseDTO.fromEntity(doacao));
    }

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
