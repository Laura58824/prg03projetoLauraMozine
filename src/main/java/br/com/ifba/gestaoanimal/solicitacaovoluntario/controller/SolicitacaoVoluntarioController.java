package br.com.ifba.gestaoanimal.solicitacaovoluntario.controller;

import br.com.ifba.gestaoanimal.enums.StatusSolicitacaoEnum;
import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.dto.AnaliseSolicitacaoRequestDTO;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.dto.MinhaSolicitacaoRequestDTO;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.dto.SolicitacaoVoluntarioRequestDTO;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.dto.SolicitacaoVoluntarioResponseDTO;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.entity.SolicitacaoVoluntario;
import br.com.ifba.gestaoanimal.solicitacaovoluntario.service.SolicitacaoVoluntarioIService;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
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

// Não existe DELETE: o service não tem exclusão (a solicitação fica como histórico; é recusada em vez de apagada)
@RestController
@RequestMapping("/api/solicitacoes-voluntario")
public class SolicitacaoVoluntarioController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "dataSolicitacao", "dataResposta", "status");

    @Autowired
    private SolicitacaoVoluntarioIService solicitacaoService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('APROVAR_VOLUNTARIO')")
    public ResponseEntity<SolicitacaoVoluntarioResponseDTO> save(@Valid @RequestBody SolicitacaoVoluntarioRequestDTO dto) {
        SolicitacaoVoluntario salva = solicitacaoService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Registrou solicitação de voluntariado (ID " + salva.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(SolicitacaoVoluntarioResponseDTO.fromEntity(salva));
    }

    // GET ?page=0&size=10&sort=dataSolicitacao,desc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    @PreAuthorize("hasAuthority('APROVAR_VOLUNTARIO')")
    public ResponseEntity<PaginaResponseDTO<SolicitacaoVoluntarioResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "dataSolicitacao", direction = Sort.Direction.DESC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<SolicitacaoVoluntarioResponseDTO> pagina = solicitacaoService.findAll(pageable).map(SolicitacaoVoluntarioResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    // "Quero ser voluntário": a pessoa logada faz o próprio pedido
    @PostMapping("/minhas")
    @PreAuthorize("hasAuthority('SOLICITAR_VOLUNTARIADO')")
    public ResponseEntity<SolicitacaoVoluntarioResponseDTO> solicitar(@Valid @RequestBody MinhaSolicitacaoRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        SolicitacaoVoluntario solicitacao = new SolicitacaoVoluntario();
        solicitacao.setSolicitante(usuario.getPessoa());
        solicitacao.setMotivacao(dto.getMotivacao().trim());
        SolicitacaoVoluntario salva = solicitacaoService.save(solicitacao); // mesmas regras: sem pedido pendente repetido
        logAuditoriaService.registrar(usuario, "Pediu para ser voluntário(a) (solicitação ID " + salva.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(SolicitacaoVoluntarioResponseDTO.fromEntity(salva));
    }

    // Solicitações da própria pessoa logada (usado pelo voluntário e pela pessoa comum)
    @GetMapping("/minhas")
    @PreAuthorize("hasAuthority('VISUALIZAR_PROPRIA_SOLICITACAO')")
    public ResponseEntity<List<SolicitacaoVoluntarioResponseDTO>> minhas() {
        Long pessoaId = sessaoUsuario.getUsuarioLogado().getPessoa().getId();
        return ResponseEntity.ok(converter(solicitacaoService.findBySolicitante(pessoaId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('APROVAR_VOLUNTARIO')")
    public ResponseEntity<SolicitacaoVoluntarioResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(SolicitacaoVoluntarioResponseDTO.fromEntity(solicitacaoService.findById(id)));
    }

    // GET /api/solicitacoes-voluntario/status/PENDENTE
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('APROVAR_VOLUNTARIO')")
    public ResponseEntity<List<SolicitacaoVoluntarioResponseDTO>> findByStatus(@PathVariable StatusSolicitacaoEnum status) {
        return ResponseEntity.ok(converter(solicitacaoService.findByStatus(status)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('APROVAR_VOLUNTARIO')")
    public ResponseEntity<SolicitacaoVoluntarioResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody SolicitacaoVoluntarioRequestDTO dto) {
        SolicitacaoVoluntario solicitacao = dto.toEntity();
        solicitacao.setId(id);
        SolicitacaoVoluntario atualizada = solicitacaoService.update(solicitacao);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou solicitação de voluntariado (ID " + atualizada.getId() + ")");
        return ResponseEntity.ok(SolicitacaoVoluntarioResponseDTO.fromEntity(atualizada));
    }

    // POST /api/solicitacoes-voluntario/2/aprovar  (corpo opcional: {"observacaoAdmin": "..."})
    @PostMapping("/{id}/aprovar")
    @PreAuthorize("hasAuthority('APROVAR_VOLUNTARIO')")
    public ResponseEntity<SolicitacaoVoluntarioResponseDTO> aprovar(@PathVariable Long id,
            @Valid @RequestBody(required = false) AnaliseSolicitacaoRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        String observacao = dto != null ? dto.getObservacaoAdmin() : null;
        SolicitacaoVoluntario aprovada = solicitacaoService.aprovar(id, usuario.getPessoa(), observacao);
        logAuditoriaService.registrar(usuario, "Aprovou solicitação de voluntariado (ID " + id + ")");
        return ResponseEntity.ok(SolicitacaoVoluntarioResponseDTO.fromEntity(aprovada));
    }

    // POST /api/solicitacoes-voluntario/2/recusar  (corpo opcional: {"observacaoAdmin": "..."})
    @PostMapping("/{id}/recusar")
    @PreAuthorize("hasAuthority('APROVAR_VOLUNTARIO')")
    public ResponseEntity<SolicitacaoVoluntarioResponseDTO> recusar(@PathVariable Long id,
            @Valid @RequestBody(required = false) AnaliseSolicitacaoRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        String observacao = dto != null ? dto.getObservacaoAdmin() : null;
        SolicitacaoVoluntario recusada = solicitacaoService.recusar(id, usuario.getPessoa(), observacao);
        logAuditoriaService.registrar(usuario, "Recusou solicitação de voluntariado (ID " + id + ")");
        return ResponseEntity.ok(SolicitacaoVoluntarioResponseDTO.fromEntity(recusada));
    }

    private List<SolicitacaoVoluntarioResponseDTO> converter(List<SolicitacaoVoluntario> lista) {
        return lista.stream().map(SolicitacaoVoluntarioResponseDTO::fromEntity).toList();
    }
}
